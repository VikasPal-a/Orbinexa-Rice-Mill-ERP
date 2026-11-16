package com.orbinexa.erp.service.impl;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.exceptions.*;
import com.orbinexa.erp.repository.*;
import com.orbinexa.erp.service.*;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service @RequiredArgsConstructor
public class AccountingServiceImpl implements AccountingService {
    private final JournalEntryRepository journalRepo;
    private final ChartOfAccountRepository coaRepo;
    private final VoucherRepository voucherRepo;
    private final PartyRepository partyRepo;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override @Transactional
    public void postJournal(String sourceType, Long sourceId, List<JournalLineSpec> specs) {
        BigDecimal totalDebit = specs.stream().map(JournalLineSpec::debit).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = specs.stream().map(JournalLineSpec::credit).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalDebit.compareTo(totalCredit) != 0 || totalDebit.compareTo(BigDecimal.ZERO) <= 0)
            throw new BusinessRuleException("Journal not balanced: debit " + totalDebit + " credit " + totalCredit);

        JournalEntry entry = JournalEntry.builder().jvNo(seqUtil.nextNumber("JV")).sourceType(sourceType).sourceId(sourceId).status(JournalEntry.Status.POSTED).entryDate(LocalDate.now()).build();
        for (JournalLineSpec s : specs) {
            entry.getLines().add(JournalEntryLine.builder().journalEntry(entry).accountCode(s.accountCode()).debit(s.debit()).credit(s.credit()).partyType(s.partyType()).partyId(s.partyId()).build());
        }
        journalRepo.save(entry);
    }

    @Override @Transactional
    public void reverseJournal(String sourceType, Long sourceId) {
        JournalEntry original = journalRepo.findBySourceTypeAndSourceIdAndStatus(sourceType, sourceId, JournalEntry.Status.POSTED)
                .orElseThrow(() -> new BusinessRuleException("No posted entry to reverse"));
        JournalEntry reversal = JournalEntry.builder().jvNo(seqUtil.nextNumber("JV")).sourceType(sourceType).sourceId(sourceId).status(JournalEntry.Status.REVERSAL).entryDate(LocalDate.now()).build();
        for (JournalEntryLine l : original.getLines()) {
            reversal.getLines().add(JournalEntryLine.builder().journalEntry(reversal).accountCode(l.getAccountCode()).debit(l.getCredit()).credit(l.getDebit()).partyType(l.getPartyType()).partyId(l.getPartyId()).build());
        }
        original.setStatus(JournalEntry.Status.REVERSED);
        journalRepo.save(original);
        journalRepo.save(reversal);
    }

    @Override @Transactional
    public Voucher createVoucher(VoucherRequest req) {
        Party party = partyRepo.findById(req.getPartyId()).orElseThrow(() -> new ResourceNotFoundException("Party not found"));
        Voucher.VoucherType type = Voucher.VoucherType.valueOf(req.getVoucherType().toUpperCase());
        Voucher.PaymentMode mode = Voucher.PaymentMode.valueOf(req.getPaymentMode().toUpperCase());
        if (type == Voucher.VoucherType.PAYMENT && party.getPartyType() != Party.PartyType.SUPPLIER) throw new BusinessRuleException("Payment must go to a supplier");
        if (type == Voucher.VoucherType.RECEIPT && party.getPartyType() != Party.PartyType.CUSTOMER) throw new BusinessRuleException("Receipt must be from a customer");

        Voucher voucher = voucherRepo.save(Voucher.builder().voucherNo(seqUtil.nextNumber("VCH")).voucherType(type).party(party).amount(req.getAmount()).paymentMode(mode).voucherDate(LocalDate.now()).status(Voucher.Status.POSTED).build());
        int cashOrBankAcc = (mode == Voucher.PaymentMode.CASH) ? 1000 : 1100;
        if (type == Voucher.VoucherType.PAYMENT) {
            postJournal("VCH", voucher.getId(), List.of(new JournalLineSpec(2000, req.getAmount(), BigDecimal.ZERO, "S", party.getId()), new JournalLineSpec(cashOrBankAcc, BigDecimal.ZERO, req.getAmount(), null, null)));
        } else {
            postJournal("VCH", voucher.getId(), List.of(new JournalLineSpec(cashOrBankAcc, req.getAmount(), BigDecimal.ZERO, null, null), new JournalLineSpec(1200, BigDecimal.ZERO, req.getAmount(), "C", party.getId())));
        }
        auditService.log(type + " " + voucher.getVoucherNo());
        return voucher;
    }

    @Override @Transactional
    public void cancelVoucher(Long voucherId) {
        Voucher v = voucherRepo.findById(voucherId).orElseThrow(() -> new ResourceNotFoundException("Voucher not found"));
        if (v.getStatus() != Voucher.Status.POSTED) throw new BusinessRuleException("Voucher not POSTED");
        reverseJournal("VCH", v.getId());
        v.setStatus(Voucher.Status.CANCELLED);
        voucherRepo.save(v);
        auditService.log("Cancelled " + v.getVoucherNo());
    }

    @Override @Transactional
    public void createManualJournal(ManualJournalRequest req) {
        if (Objects.equals(req.getDebitAccount(), req.getCreditAccount())) throw new BusinessRuleException("Debit and credit accounts must be different");
        postJournal("MANUAL", System.currentTimeMillis(), List.of(new JournalLineSpec(req.getDebitAccount(), req.getAmount(), BigDecimal.ZERO, null, null), new JournalLineSpec(req.getCreditAccount(), BigDecimal.ZERO, req.getAmount(), null, null)));
        auditService.log("Manual journal " + req.getAmount());
    }

    @Override public List<Voucher> getAllVouchers() { return voucherRepo.findAll(); }
    @Override public List<JournalEntry> getAllJournals() { return journalRepo.findAll(); }
    @Override public List<ChartOfAccount> getChartOfAccounts() { return coaRepo.findAll(); }

    @Override public Map<String, Object> getFinancialSummary() {
        List<ChartOfAccount> accounts = coaRepo.findAll();
        List<JournalEntryLine> allLines = journalRepo.findAll().stream().flatMap(j -> j.getLines().stream()).toList();
        List<Map<String, Object>> trialBalance = new ArrayList<>();
        BigDecimal income = BigDecimal.ZERO, expense = BigDecimal.ZERO, assets = BigDecimal.ZERO, liabilities = BigDecimal.ZERO, equity = BigDecimal.ZERO;
        for (ChartOfAccount acc : accounts) {
            BigDecimal dr = allLines.stream().filter(l -> l.getAccountCode().equals(acc.getCode())).map(JournalEntryLine::getDebit).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal cr = allLines.stream().filter(l -> l.getAccountCode().equals(acc.getCode())).map(JournalEntryLine::getCredit).reduce(BigDecimal.ZERO, BigDecimal::add);
            trialBalance.add(Map.of("code", acc.getCode(), "name", acc.getName(), "type", acc.getAccountType(), "debit", dr, "credit", cr));
            switch (acc.getAccountType()) {
                case INCOME -> income = income.add(cr.subtract(dr));
                case EXPENSE -> expense = expense.add(dr.subtract(cr));
                case ASSET -> assets = assets.add(dr.subtract(cr));
                case LIABILITY -> liabilities = liabilities.add(cr.subtract(dr));
                case EQUITY -> equity = equity.add(cr.subtract(dr));
            }
        }
        Map<String, Object> res = new HashMap<>();
        res.put("trialBalance", trialBalance); res.put("income", income); res.put("expense", expense);
        res.put("profit", income.subtract(expense)); res.put("assets", assets); res.put("liabilities", liabilities); res.put("equity", equity);
        return res;
    }
}
