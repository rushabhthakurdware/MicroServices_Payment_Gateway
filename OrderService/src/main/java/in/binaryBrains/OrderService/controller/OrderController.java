package in.binaryBrains.OrderService.controller;

import in.binaryBrains.OrderService.dto.PaymentRequestDTO;
import in.binaryBrains.OrderService.dto.ApiResponse;
import in.binaryBrains.OrderService.dto.OrderRequestDTO;
import in.binaryBrains.OrderService.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
//@RequestMapping("/Api")
public class OrderController {


    @Autowired
    OrderService orderService;

    @PostMapping("/place-order")
    ResponseEntity<ApiResponse>placeOrder(@RequestBody OrderRequestDTO orderRequestDTO){
//        ApiResponse response = orderService.placeOrder(orderRequestDTO);
        ApiResponse response = orderService.placeOrderWithKafka(orderRequestDTO);

//        return new ResponseEntity<>(response, HttpStatus.OK);  issue :can be error or output
        return new ResponseEntity<>(response,HttpStatusCode.valueOf((response.getCode())));
    }

    @GetMapping ("/" )
    public int get(@RequestBody PaymentRequestDTO paymentRequestDTO){
        RestTemplateProvider restTemplate = new RestTemplateProvider();
        int amount = paymentRequestDTO.getAmount().intValue();
//        amountAndIdDTO.addAttribute("model", new UserData());
        return amount;

    }

    private class RestTemplateProvider {
    }
}
