package in.binaryBrains.OrderService.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Builder
@Data  //creates getter setter
public class OrderKafkaDTO {
    UUID orderId;
    String remark;
    String orderStatus;
}
