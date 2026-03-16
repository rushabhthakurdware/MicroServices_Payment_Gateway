package in.binaryBrains.PaymentService.exceptional;

import in.binaryBrains.PaymentService.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Controller
public class GlobalExceptionalHandler {
    @ExceptionHandler
    ResponseEntity<ApiResponse>handle(RuntimeException e){
        return ResponseEntity.internalServerError().body(ApiResponse.builder()
                .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("error"+e.getMessage())
                .result("failed")
                .build());
    }


}
