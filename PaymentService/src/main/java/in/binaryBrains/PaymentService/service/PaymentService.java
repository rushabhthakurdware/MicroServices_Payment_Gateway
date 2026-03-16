package in.binaryBrains.PaymentService.service;

import in.binaryBrains.PaymentService.dto.ApiResponse;
import in.binaryBrains.PaymentService.dto.OrderKafkaDTO;
import in.binaryBrains.PaymentService.dto.PaymentRequestDto;
import in.binaryBrains.PaymentService.model.Transaction;
import in.binaryBrains.PaymentService.model.User;
import in.binaryBrains.PaymentService.repository.OrderTransactionRepo;
import in.binaryBrains.PaymentService.repository.UserRepo;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
public class PaymentService {

    @Autowired
    UserRepo userRepo;

    @Autowired
    KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    OrderTransactionRepo orderTransactionRepo;

    @Autowired
    ObjectMapper objectMapper;

    @Transactional
    public ApiResponse doPayment(@RequestBody PaymentRequestDto paymentRequestDto){
        User user=null;
        ApiResponse response= null;
        Optional<User> userOptional=  userRepo.findById(paymentRequestDto.getUserId());

        try{
            if(userOptional.isPresent()) {
                user = userOptional.get();
                log.info("bal is {}",user.getBalance().doubleValue());
                Double bal = user.getBalance().doubleValue();
                log.info("bal is {}",bal);

                if (user.getBalance().doubleValue() == paymentRequestDto.getAmount()) {
//               check and update balanceif possible
//                    Double bal = user.getBalance().doubleValue();
                    bal -= paymentRequestDto.getAmount();
                    user.setBalance(bal);
//                updated new balance
                    userRepo.save(user);

                    Transaction transactionRepo = Transaction.builder()
                            .amount(paymentRequestDto.getAmount().toString())
                            .user_id(""+paymentRequestDto.getUserId())
                            .status("completed")
                            .product_id(""+paymentRequestDto.getProductId())
                            .creatAt(LocalDateTime.now())
                            .updateAt(LocalDateTime.now())
                            .build();

                    orderTransactionRepo.save(transactionRepo);

                    response = ApiResponse.builder()
                            .code(HttpStatus.OK.value())
                            .message("Payment successful")
                            .result("success")
                            .build();

                    return response;

                } else {
                    response = ApiResponse.builder()
                            .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                            .message("Not enough balance ")
                            .result("failed")
                            .build();
                    return response;
                }
            }                                                                                                                                                                                            else{
                response = ApiResponse.builder()
                        .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .message("Not enough balance ")
                        .result("failed")
                        .build();
                return response;
            }

        }catch(Exception e){
        log.error("exception {}",e.getMessage());
            response = ApiResponse.builder()
                    .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error "+ e.getMessage())
                    .result("failed")
                    .build();

            throw new RuntimeException(e.getMessage());

    }
    }

//    @Transactional


    @KafkaListener(topics = "order-place", groupId = "payment-service-group")
    public void doPaymentConsumer(String json){
        log.info("Kafka message recieved : {}", json);
        PaymentRequestDto paymentRequestDto = objectMapper.readValue(json , PaymentRequestDto.class);
        User user=null;
        ApiResponse response= null;
        Optional<User> userOptional=  userRepo.findById(paymentRequestDto.getUserId());

        try{
            if(userOptional.isPresent()) {
                user = userOptional.get();
                log.info("bal is {}",user.getBalance().doubleValue());
                Double bal = user.getBalance().doubleValue();
                log.info("bal is {}",bal);

                if (user.getBalance().doubleValue() == paymentRequestDto.getAmount()) {
//               check and update balanceif possible
//                    Double bal = user.getBalance().doubleValue();
                    bal -= paymentRequestDto.getAmount();
                    user.setBalance(bal);
//                updated new balance
                    userRepo.save(user);

                    Transaction transactionRepo = Transaction.builder()
                            .amount(paymentRequestDto.getAmount().toString())
                            .user_id(""+paymentRequestDto.getUserId())
                            .status("completed")
                            .product_id(paymentRequestDto.getProductId())
                            .creatAt(LocalDateTime.now())
                            .updateAt(LocalDateTime.now())
                            .build();

                    orderTransactionRepo.save(transactionRepo);
                    OrderKafkaDTO orderDetails = OrderKafkaDTO.builder()
                            .orderId(paymentRequestDto.getOrderId())
                            .remark("payment successfully proceed")
                            .orderStatus("suceess").build();

                    String orderDetailsStr = objectMapper.writeValueAsString(orderDetails);
                    sendMessage(orderDetailsStr);
//                    response = ApiResponse.builder()
//                            .code(HttpStatus.OK.value())
//                            .message("Payment successful")
//                            .result("success")
//                            .build();
//
//                    return response;

                } else {
//                    response = ApiResponse.builder()
//                            .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
//                            .message("Not enough balance ")
//                            .result("failed")
//                            .build();
//                    return response;
                    OrderKafkaDTO orderDetails = OrderKafkaDTO.builder()
                            .orderId(paymentRequestDto.getOrderId())
                            .remark("Balance not enough")
                            .orderStatus("failed").build();

                    String orderDetailsStr = objectMapper.writeValueAsString(orderDetails);

                    sendMessage(orderDetailsStr);
                }
            }                                                                                                                                                                                            else{
//                response = ApiResponse.builder()
//                        .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
//                        .message("Not enough balance ")
//                        .result("failed")
//                        .build();
//                return response;
                OrderKafkaDTO orderDetails = OrderKafkaDTO.builder()
                        .orderId(paymentRequestDto.getOrderId())
                        .remark("user not found")
                        .orderStatus("Invalid user id ").build();

                String orderDetailsStr = objectMapper.writeValueAsString(orderDetails);

                sendMessage(orderDetailsStr);
            }

        }catch(Exception e){
            log.error("exception {}",e.getMessage());
//            response = ApiResponse.builder()
//                    .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
//                    .message("Error "+ e.getMessage())
//                    .result("failed")
//                    .build();
            OrderKafkaDTO orderDetails = OrderKafkaDTO.builder()
                    .orderId(paymentRequestDto.getOrderId())
                    .remark("Internal error occured")
                    .orderStatus("suceess").build();

            String orderDetailsStr = objectMapper.writeValueAsString(orderDetails);

            sendMessage(orderDetailsStr);
//            throw new RuntimeException(e.getMessage());

        }
    }
    void sendMessage(String message){
        kafkaTemplate.send("payment-response",message);
    }
}
