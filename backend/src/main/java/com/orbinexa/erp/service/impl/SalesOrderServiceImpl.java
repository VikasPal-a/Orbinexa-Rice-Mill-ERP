package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.SalesOrderCreateRequest;
import com.orbinexa.erp.dto.ErpDtos.SalesOrderLineRequest;
import com.orbinexa.erp.entity.Material;
import com.orbinexa.erp.entity.Party;
import com.orbinexa.erp.entity.SalesOrder;
import com.orbinexa.erp.entity.SalesOrderLine;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.DeliveryChallanRepository;
import com.orbinexa.erp.repository.MaterialRepository;
import com.orbinexa.erp.repository.PartyRepository;
import com.orbinexa.erp.repository.SalesOrderRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.SalesOrderService;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesOrderServiceImpl implements SalesOrderService {

    private final SalesOrderRepository soRepo;
    private final DeliveryChallanRepository dcRepo;
    private final PartyRepository partyRepo;
    private final MaterialRepository materialRepo;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<SalesOrder> getSalesOrders(SalesOrder.Status status, Long customerId) {
        return soRepo.findFiltered(status, customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<SalesOrder> getSalesOrdersPaged(int page, int size, String search, SalesOrder.Status status, Long customerId) {
        Page<Long> idPage = soRepo.findPagedIds(status, customerId, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size));
        if (idPage.isEmpty()) {
            return PagedResponse.of(idPage, Collections.emptyList());
        }
        return PagedResponse.of(idPage, soRepo.findByIdInWithDetails(idPage.getContent()));
    }

    @Override
    @Transactional
    public SalesOrder createSalesOrder(SalesOrderCreateRequest req) {
        Party customer = requireCustomer(req.getPartyId());
        SalesOrder so = SalesOrder.builder()
                .soNo(seqUtil.nextNumber("SO"))
                .customer(customer)
                .orderDate(LocalDate.now())
                .paymentTerms(req.getPaymentTerms() != null ? req.getPaymentTerms() : customer.getPaymentTerms())
                .shippingAddress(req.getShippingAddress() != null ? req.getShippingAddress() : customer.getAddress())
                .status(SalesOrder.Status.DRAFT)
                .build();
        applyCommonOrderFields(so, customer, req);
        populateOrderLines(so, req.getLines());

        SalesOrder saved = soRepo.save(so);
        auditService.log("Created Sales Order " + saved.getSoNo() + " for " + customer.getName());
        return saved;
    }

    @Override
    @Transactional
    public SalesOrder updateSalesOrder(Long id, SalesOrderCreateRequest req) {
        SalesOrder so = requireOrder(id);
        if (so.getStatus() != SalesOrder.Status.DRAFT) {
            throw new BusinessRuleException("Only DRAFT sales order can be edited");
        }
        Party customer = requireCustomer(req.getPartyId());
        so.setCustomer(customer);
        so.setPaymentTerms(req.getPaymentTerms());
        so.setShippingAddress(req.getShippingAddress());
        applyCommonOrderFields(so, customer, req);
        so.getLines().clear();
        populateOrderLines(so, req.getLines());

        SalesOrder saved = soRepo.save(so);
        auditService.log("Updated Sales Order " + saved.getSoNo());
        return saved;
    }

    @Override
    @Transactional
    public void deleteSalesOrder(Long id) {
        SalesOrder so = requireOrder(id);
        if (so.getStatus() != SalesOrder.Status.DRAFT && so.getStatus() != SalesOrder.Status.CANCELLED) {
            throw new BusinessRuleException("Only DRAFT or CANCELLED sales order can be deleted");
        }
        if (dcRepo.existsBySalesOrderId(so.getId())) {
            throw new BusinessRuleException("Cannot delete sales order with linked delivery challans");
        }
        soRepo.delete(so);
        auditService.log("Deleted Sales Order " + so.getSoNo());
    }

    @Override
    @Transactional
    public void approveSalesOrder(Long id) {
        SalesOrder so = requireOrder(id);
        if (so.getStatus() != SalesOrder.Status.DRAFT) {
            throw new BusinessRuleException("Only DRAFT order can be approved");
        }
        so.setStatus(SalesOrder.Status.APPROVED);
        soRepo.save(so);
        auditService.log("Approved Sales Order " + so.getSoNo());
    }

    @Override
    @Transactional
    public void cancelSalesOrder(Long id) {
        SalesOrder so = requireOrder(id);
        if (so.getStatus() != SalesOrder.Status.DRAFT && so.getStatus() != SalesOrder.Status.APPROVED) {
            throw new BusinessRuleException("Already processed");
        }
        so.setStatus(SalesOrder.Status.CANCELLED);
        soRepo.save(so);
        auditService.log("Cancelled Sales Order " + so.getSoNo());
    }

    private SalesOrder requireOrder(Long id) {
        return soRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found"));
    }

    private Party requireCustomer(Long partyId) {
        Party customer = partyRepo.findById(partyId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (customer.getPartyType() != Party.PartyType.CUSTOMER) {
            throw new BusinessRuleException("Party is not a CUSTOMER");
        }
        return customer;
    }

    private void applyCommonOrderFields(SalesOrder so, Party customer, SalesOrderCreateRequest req) {
        String placeOfSupply = (req.getPlaceOfSupply() != null && !req.getPlaceOfSupply().isBlank())
                ? req.getPlaceOfSupply().trim()
                : customer.getState();
        so.setCustomerPoNo(req.getCustomerPoNo());
        so.setExpectedDeliveryDate(req.getExpectedDeliveryDate());
        so.setPlaceOfSupply(placeOfSupply);
        so.setBrokerName(req.getBrokerName());
        so.setFreightTerms(req.getFreightTerms());
        so.setRemarks(req.getRemarks());
    }

    private void populateOrderLines(SalesOrder so, List<SalesOrderLineRequest> lineRequests) {
        for (SalesOrderLineRequest l : lineRequests) {
            Material mat = materialRepo.findById(l.getMaterialId())
                    .orElseThrow(() -> new ResourceNotFoundException("Material not found"));
            so.getLines().add(SalesOrderLine.builder()
                    .salesOrder(so)
                    .material(mat)
                    .quantity(l.getQuantity())
                    .rate(l.getRate())
                    .bagCount(l.getBagCount())
                    .packagingType(l.getPackagingType())
                    .discountPercent(l.getDiscountPercent() != null ? l.getDiscountPercent() : BigDecimal.ZERO)
                    .gstRate(l.getGstRate() != null ? l.getGstRate() : BigDecimal.ZERO)
                    .build());
        }
    }
}

