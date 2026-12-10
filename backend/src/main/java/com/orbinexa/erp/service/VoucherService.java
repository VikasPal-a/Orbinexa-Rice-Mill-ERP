package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.VoucherRequest;
import com.orbinexa.erp.entity.Voucher;

import java.util.List;

/**
 * ISP-segregated service contract for Payment and Receipt Vouchers.
 */
public interface VoucherService {
    Voucher createVoucher(VoucherRequest req);
    void cancelVoucher(Long voucherId);
    List<Voucher> getAllVouchers();
    PagedResponse<Voucher> getVouchersPaged(int page, int size, String search, Voucher.VoucherType voucherType, Voucher.Status status);
}

