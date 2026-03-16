package in.binaryBrains.PaymentService.controller;

import in.binaryBrains.PaymentService.dto.ApiResponse;
import in.binaryBrains.PaymentService.dto.PaymentRequestDto;
import in.binaryBrains.PaymentService.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {
    @Autowired
    PaymentService paymentService;

    @PostMapping("/payment")
    ResponseEntity<ApiResponse>doPayment(@RequestBody PaymentRequestDto paymentRequestDto){
        ApiResponse response = paymentService.doPayment(paymentRequestDto);
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getCode()));
    }
}
