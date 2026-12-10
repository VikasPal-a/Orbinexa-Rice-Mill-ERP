package com.orbinexa.erp.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.domain.Page;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ErpDtos {
    @Data @AllArgsConstructor public static class PagedResponse<T> {
        private List<T> content;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
        private boolean first;
        private boolean last;

        public static <T> PagedResponse<T> of(Page<T> p) {
            return new PagedResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages(), p.isFirst(), p.isLast());
        }

        public static <T> PagedResponse<T> of(Page<?> idPage, List<T> resolvedContent) {
            return new PagedResponse<>(resolvedContent, idPage.getNumber(), idPage.getSize(), idPage.getTotalElements(), idPage.getTotalPages(), idPage.isFirst(), idPage.isLast());
        }
    }
    @Data public static class LoginRequest { @NotBlank private String username; @NotBlank private String password; }
    @Data @AllArgsConstructor public static class AuthResponse { private String token; private String username; private String role; private List<String> permissions; }
    @Data public static class OrderLineRequest { @NotNull private Long materialId; @NotNull @DecimalMin("0.001") private BigDecimal quantity; @NotNull @DecimalMin("0.01") private BigDecimal rate; }
    @Data public static class OrderCreateRequest { @NotNull private Long partyId; @NotEmpty private List<OrderLineRequest> lines; }
    @Data public static class RequisitionRequest { @NotNull private Long materialId; @NotNull @DecimalMin("0.001") private BigDecimal quantity; private String note; }
    @Data public static class ConvertReqRequest { @NotNull private Long supplierId; @NotNull @DecimalMin("0.01") private BigDecimal rate; }

    // Weighbridge & GRN DTOs
    @Data public static class ReceiveGoodsRequest {
        private String truckNumber;
        private BigDecimal grossWeight;
        private BigDecimal tareWeight;
        private BigDecimal netWeight;
        private Integer bagCount;
        private String remarks;
        private List<GrnLineUpdateRequest> lines;
    }
    @Data public static class GrnLineUpdateRequest { @NotNull private Long materialId; @NotNull @DecimalMin("0.001") private BigDecimal quantity; @NotNull @DecimalMin("0.01") private BigDecimal rate; }
    @Data public static class GrnUpdateRequest {
        private String truckNumber;
        private BigDecimal grossWeight;
        private BigDecimal tareWeight;
        private BigDecimal netWeight;
        private Integer bagCount;
        private String remarks;
        @NotEmpty private List<GrnLineUpdateRequest> lines;
    }

    // Industry O2C (Sales Order, Dispatch/Weighbridge, Tax Invoice) DTOs
    @Data public static class SalesOrderLineRequest {
        @NotNull private Long materialId;
        @NotNull @DecimalMin("0.001") private BigDecimal quantity;
        @NotNull @DecimalMin("0.01") private BigDecimal rate;
        private Integer bagCount;
        private String packagingType;
        private BigDecimal discountPercent;
        private BigDecimal gstRate;
    }

    @Data public static class SalesOrderCreateRequest {
        @NotNull private Long partyId;
        private String customerPoNo;
        private LocalDate expectedDeliveryDate;
        private String paymentTerms;
        private String placeOfSupply;
        private String shippingAddress;
        private String brokerName;
        private String freightTerms;
        private String remarks;
        @NotEmpty private List<SalesOrderLineRequest> lines;
    }

    @Data public static class DeliveryDispatchRequest {
        private String vehicleNumber;
        private String driverName;
        private String driverPhone;
        private String transporterName;
        private String lrNumber;
        private String ewayBillNo;
        private BigDecimal grossWeight;
        private BigDecimal tareWeight;
        private BigDecimal netWeight;
        private Integer bagCount;
        private String warehouseName;
        private String remarks;
    }

    @Data public static class SalesInvoiceCreateRequest {
        private BigDecimal freightCharges;
        private LocalDate dueDate;
    }

    // Invoice & Payment DTOs (Shared across P2P & O2C in Financial Module)
    @Data public static class InvoicePaymentRequest {
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        @NotBlank private String paymentMode;
        private LocalDate paymentDate;
        private String reference;
    }

    // Return DTO
    @Data public static class ReturnRequest {
        @NotNull private Long invoiceId;
        @NotNull @DecimalMin("0.001") private BigDecimal quantity;
        private String reason;
    }

    // Supplier Pending Payment Summary DTO
    @Data @AllArgsConstructor public static class SupplierPaymentSummary {
        private Long supplierId;
        private String supplierName;
        private Long invoiceCount;
        private BigDecimal totalInvoiced;
        private BigDecimal totalPaid;
        private BigDecimal pendingAmount;
    }

    // Customer Pending Collection Summary DTO
    @Data @AllArgsConstructor public static class CustomerPaymentSummary {
        private Long customerId;
        private String customerName;
        private String customerGstin;
        private Long invoiceCount;
        private BigDecimal totalBilled;
        private BigDecimal totalReceived;
        private BigDecimal pendingAmount;
    }

    @Data public static class StockAdjustRequest { @NotNull private Long materialId; @NotNull private BigDecimal quantityDelta; @NotBlank private String reason; }
    @Data public static class ProductionRequest { @NotNull @DecimalMin("0.001") private BigDecimal paddyQty; @DecimalMin("0") private BigDecimal riceQty = BigDecimal.ZERO; @DecimalMin("0") private BigDecimal branQty = BigDecimal.ZERO; @DecimalMin("0") private BigDecimal huskQty = BigDecimal.ZERO; }
    @Data public static class VoucherRequest {
        @NotBlank private String voucherType;
        @NotNull private Long partyId;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        @NotBlank private String paymentMode;
        public VoucherRequest() {}
        public VoucherRequest(String voucherType, Long partyId, BigDecimal amount, String paymentMode) {
            this.voucherType = voucherType;
            this.partyId = partyId;
            this.amount = amount;
            this.paymentMode = paymentMode;
        }
    }
    @Data public static class ManualJournalRequest { @NotNull private Integer debitAccount; @NotNull private Integer creditAccount; @NotNull @DecimalMin("0.01") private BigDecimal amount; }
    @Data public static class CreateUserRequest { @NotBlank private String username; @Size(min = 6) private String password; @NotBlank private String roleName; }
    @Data public static class RolePermissionRequest { @NotBlank private String roleName; @NotNull private List<String> permissions; }
    @Data public static class ReportRunRequest { @NotBlank private String reportCode; private LocalDate fromDate; private LocalDate toDate; }
    @Data public static class RegisterReportRequest { @NotBlank private String code; @NotBlank private String name; @NotBlank private String datasetKey; }
}
