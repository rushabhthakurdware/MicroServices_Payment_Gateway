package in.binaryBrains.OrderService.dto;

import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponse {
    Integer code;
    String message;
    String result;
}
