package com.orbinexa.erp.dto;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ErpDtos {
    @Data public static class LoginRequest { @NotBlank private String username; @NotBlank private String password; }
    @Data @AllArgsConstructor public static class AuthResponse { private String token; private String username; private String role; private List<String> permissions; }
    @Data public static class OrderLineRequest { @NotNull private Long materialId; @NotNull @DecimalMin("0.001") private BigDecimal quantity; @NotNull @DecimalMin("0.01") private BigDecimal rate; }
    @Data public static class OrderCreateRequest { @NotNull private Long partyId; @NotEmpty private List<OrderLineRequest> lines; }
    @Data public static class RequisitionRequest { @NotNull private Long materialId; @NotNull @DecimalMin("0.001") private BigDecimal quantity; private String note; }
    @Data public static class ConvertReqRequest { @NotNull private Long supplierId; @NotNull @DecimalMin("0.01") private BigDecimal rate; }
    @Data public static class GrnLineUpdateRequest { @NotNull private Long materialId; @NotNull @DecimalMin("0.001") private BigDecimal quantity; @NotNull @DecimalMin("0.01") private BigDecimal rate; }
    @Data public static class GrnUpdateRequest { @NotEmpty private List<GrnLineUpdateRequest> lines; }
    @Data public static class ReturnRequest { @NotNull private Long invoiceId; @NotNull @DecimalMin("0.001") private BigDecimal quantity; }
    @Data public static class StockAdjustRequest { @NotNull private Long materialId; @NotNull private BigDecimal quantityDelta; @NotBlank private String reason; }
    @Data public static class ProductionRequest { @NotNull @DecimalMin("0.001") private BigDecimal paddyQty; @DecimalMin("0") private BigDecimal riceQty = BigDecimal.ZERO; @DecimalMin("0") private BigDecimal branQty = BigDecimal.ZERO; @DecimalMin("0") private BigDecimal huskQty = BigDecimal.ZERO; }
    @Data public static class VoucherRequest { @NotBlank private String voucherType; @NotNull private Long partyId; @NotNull @DecimalMin("0.01") private BigDecimal amount; @NotBlank private String paymentMode; }
    @Data public static class ManualJournalRequest { @NotNull private Integer debitAccount; @NotNull private Integer creditAccount; @NotNull @DecimalMin("0.01") private BigDecimal amount; }
    @Data public static class CreateUserRequest { @NotBlank private String username; @Size(min = 6) private String password; @NotBlank private String roleName; }
    @Data public static class RolePermissionRequest { @NotBlank private String roleName; @NotNull private List<String> permissions; }
    @Data public static class ReportRunRequest { @NotBlank private String reportCode; private LocalDate fromDate; private LocalDate toDate; }
    @Data public static class RegisterReportRequest { @NotBlank private String code; @NotBlank private String name; @NotBlank private String datasetKey; }
}
