package in.binaryBrains.PaymentService.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class PaymentRequestDto {
    Long userId;
    Double amount;
    String productId;
    UUID orderId;

}
