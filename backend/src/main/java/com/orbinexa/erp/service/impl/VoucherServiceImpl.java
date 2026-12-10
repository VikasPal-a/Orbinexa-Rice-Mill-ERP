package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.VoucherRequest;
import com.orbinexa.erp.entity.Party;
import com.orbinexa.erp.entity.Voucher;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.PartyRepository;
import com.orbinexa.erp.repository.VoucherRepository;
import com.orbinexa.erp.service.AccountingService.JournalLineSpec;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.JournalService;
import com.orbinexa.erp.service.VoucherService;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {

    private static final int ACCOUNTS_PAYABLE_CODE = 2000;
    private static final int ACCOUNTS_RECEIVABLE_CODE = 1200;

    private final VoucherRepository voucherRepo;
    private final PartyRepository partyRepo;
    private final JournalService journalService;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional
    public Voucher createVoucher(VoucherRequest req) {
        Party party = partyRepo.findById(req.getPartyId())
                .orElseThrow(() -> new ResourceNotFoundException("Party not found"));
        Voucher.VoucherType type = Voucher.VoucherType.valueOf(req.getVoucherType().toUpperCase());
        Voucher.PaymentMode mode = Voucher.PaymentMode.valueOf(req.getPaymentMode().toUpperCase());

        if (type == Voucher.VoucherType.PAYMENT && party.getPartyType() != Party.PartyType.SUPPLIER) {
            throw new BusinessRuleException("Payment must go to a supplier");
        }
        if (type == Voucher.VoucherType.RECEIPT && party.getPartyType() != Party.PartyType.CUSTOMER) {
            throw new BusinessRuleException("Receipt must be from a customer");
        }

        Voucher voucher = voucherRepo.save(Voucher.builder()
                .voucherNo(seqUtil.nextNumber("VCH"))
                .voucherType(type)
                .party(party)
                .amount(req.getAmount())
                .paymentMode(mode)
                .voucherDate(LocalDate.now())
                .status(Voucher.Status.POSTED)
                .build());

        int cashOrBankAcc = mode.getGlAccountCode();
        if (type == Voucher.VoucherType.PAYMENT) {
            journalService.postJournal("VCH", voucher.getId(), List.of(
                    new JournalLineSpec(ACCOUNTS_PAYABLE_CODE, req.getAmount(), BigDecimal.ZERO, "S", party.getId()),
                    new JournalLineSpec(cashOrBankAcc, BigDecimal.ZERO, req.getAmount(), null, null)
            ));
        } else {
            journalService.postJournal("VCH", voucher.getId(), List.of(
                    new JournalLineSpec(cashOrBankAcc, req.getAmount(), BigDecimal.ZERO, null, null),
                    new JournalLineSpec(ACCOUNTS_RECEIVABLE_CODE, BigDecimal.ZERO, req.getAmount(), "C", party.getId())
            ));
        }

        auditService.log(type + " " + voucher.getVoucherNo());
        return voucher;
    }

    @Override
    @Transactional
    public void cancelVoucher(Long voucherId) {
        Voucher v = voucherRepo.findById(voucherId)
                .orElseThrow(() -> new ResourceNotFoundException("Voucher not found"));
        if (v.getStatus() != Voucher.Status.POSTED) {
            throw new BusinessRuleException("Voucher not POSTED");
        }
        journalService.reverseJournal("VCH", v.getId());
        v.setStatus(Voucher.Status.CANCELLED);
        voucherRepo.save(v);
        auditService.log("Cancelled " + v.getVoucherNo());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voucher> getAllVouchers() {
        return voucherRepo.findAllOrdered();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Voucher> getVouchersPaged(int page, int size, String search, Voucher.VoucherType voucherType, Voucher.Status status) {
        return PagedResponse.of(voucherRepo.findPaged(voucherType, status, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }
}

