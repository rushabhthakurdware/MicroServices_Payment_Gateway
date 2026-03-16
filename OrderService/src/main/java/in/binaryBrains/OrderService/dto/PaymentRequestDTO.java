package in.binaryBrains.OrderService.dto;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Builder
@Data
public class PaymentRequestDTO {

    Long user_id;
    Double amount;
    String product_id;
    UUID orderId;
}

