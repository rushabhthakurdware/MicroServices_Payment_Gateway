package in.binaryBrains.PaymentService.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponse {

        Integer code;
        String message;
        String result;


}
