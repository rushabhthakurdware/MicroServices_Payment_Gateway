package in.binaryBrains.OrderService.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderRequestDTO {
    String user_id;
    Long product_id;
    AddressDTO address;
}
