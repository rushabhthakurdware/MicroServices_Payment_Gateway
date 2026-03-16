package in.binaryBrains.OrderService.service;

import in.binaryBrains.OrderService.dto.*;
import in.binaryBrains.OrderService.model.AddressModel;
import in.binaryBrains.OrderService.model.productModel;
import in.binaryBrains.OrderService.model.OrderDetailsModel;
import in.binaryBrains.OrderService.repository.AddressRepo;

//import in.binaryBrains.OrderService.repository.AmountAndIdRepo;
import in.binaryBrains.OrderService.repository.OrderDetailsRepo;

import in.binaryBrains.OrderService.repository.ProductRepo;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.UUID;


@Service
@Slf4j
public class OrderService {
    @Autowired
    AddressRepo addressRepo;

    @Autowired
    OrderDetailsRepo orderDetailsRepo;

    @Autowired
    ProductRepo productRepo;

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    KafkaTemplate<String , String > kafkaTemplate;

    @Autowired
    ObjectMapper objectMapper;



    @Builder
    public ApiResponse placeOrder(OrderRequestDTO orderRequestDTO){


//        AddressModel addressModel =new AddressModel();
//        addressModel.getPot_no(orderRequestDTO.getAddress().getPlot_no()) =AddressModel.builder();
          try {
              AddressDTO addressDTO = orderRequestDTO.getAddress();
              AddressModel addressModel = AddressModel.builder()
                      .plot_no(addressDTO.getPlot_no())
                      .addressLine1(addressDTO.getAddressLine1())
                      .addressLine2(addressDTO.getAddressLine2())
                      .city(addressDTO.getCity())
                      .pincode(addressDTO.getPincode())
                      .state(addressDTO.getState())
                      .mobile_no(addressDTO.getMobile_no())
                      .build();

//          OrderDetailsModel orderDetailsModel = new OrderDetailsModel();
              OrderDetailsModel orderDetailsModel = OrderDetailsModel.builder()
                      .user_Id(orderRequestDTO.getUser_id())
                      .product_Id(orderRequestDTO.getProduct_id().toString())
                      .address(addressModel)
                      .build();

                //amount using product id from database (table products)
                Double amount =null ;
                Optional<productModel>opProduct = productRepo.findById(orderRequestDTO.getProduct_id());
                if(opProduct.isPresent()){
                    productModel product = opProduct.get();
                    amount = product.getPrice().doubleValue();
                }else{
                    throw new RuntimeException("product not found");
                }
                //api call payment
              HttpEntity<PaymentRequestDTO>request = new HttpEntity<>(PaymentRequestDTO.builder()
                      .user_id(Long.parseLong(orderRequestDTO.getUser_id()))
                      .product_id(orderRequestDTO.getProduct_id().toString())
                      .amount(amount)
                      .build()
                      );

                ResponseEntity<Object> response= restTemplate
                        .exchange("http://127.0.0.1:7070/payment", HttpMethod.POST,request,Object.class);

                //if api call is success then only we place order
              if(response.getStatusCode()==HttpStatus.OK){
                  orderDetailsModel.setOrderStatus("sucess");
                  addressRepo.save(addressModel);
                  orderDetailsRepo.save(orderDetailsModel);

              } else{
                  orderDetailsModel.setOrderStatus("Failed");
                  orderDetailsModel.setRemark("payment failed");
                  addressRepo.save(addressModel);
                  orderDetailsRepo.save(orderDetailsModel);
                  ApiResponse apiResponse = ApiResponse.builder()
                          .message("Order Failed")
                          .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                          .result("Failed").build();
                  return apiResponse;
              }
                //orderservice and paymentservice both as to be running



              ApiResponse apiResponse = ApiResponse.builder()
                      .message("Order -place successfully")
                      .code(HttpStatus.OK.value())
                      .result("sucess").build();

              return apiResponse;
          }catch(Exception ex){
              log.error("Exception : {}",ex.getMessage());
              ApiResponse apiResponse = ApiResponse.builder()
                      .message("Error")
                      .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                      .result("failder").build();
              return apiResponse;
          }
    }

    public ApiResponse placeOrderWithKafka(OrderRequestDTO orderRequestDTO){


//        AddressModel addressModel =new AddressModel();
//        addressModel.getPot_no(orderRequestDTO.getAddress().getPlot_no()) =AddressModel.builder();
        try {
            AddressDTO addressDTO = orderRequestDTO.getAddress();
            AddressModel addressModel = AddressModel.builder()
                    .plot_no(addressDTO.getPlot_no())
                    .addressLine1(addressDTO.getAddressLine1())
                    .addressLine2(addressDTO.getAddressLine2())
                    .city(addressDTO.getCity())
                    .pincode(addressDTO.getPincode())
                    .state(addressDTO.getState())
                    .mobile_no(addressDTO.getMobile_no())
                    .build();

//          OrderDetailsModel orderDetailsModel = new OrderDetailsModel();

            UUID orderId = UUID.randomUUID();
            OrderDetailsModel orderDetailsModel = OrderDetailsModel.builder()
                    .user_Id(orderRequestDTO.getUser_id())
                    .product_Id(orderRequestDTO.getProduct_id().toString())
                    .address(addressModel)
                    .build();

            //amount using product id from database (table products)
            Double amount =null ;
            Optional<productModel>opProduct = productRepo.findById(orderRequestDTO.getProduct_id());
            if(opProduct.isPresent()){
                productModel product = opProduct.get();
                amount = product.getPrice().doubleValue();
            }else{
                throw new RuntimeException("product not found");
            }
            PaymentRequestDTO paymentRequestDTO =PaymentRequestDTO.builder()
                    .orderId(orderId)
                    .user_id(Long.parseLong(orderRequestDTO.getUser_id()))
                    .product_id(orderRequestDTO.getProduct_id().toString())
                    .amount(amount).build();

            String json = objectMapper.writeValueAsString(paymentRequestDTO);

            //      produce message for kafka so payment service can process the order
            kafkaTemplate.send("order-place", json);

            orderDetailsModel.setOrderStatus("Pending");
            addressRepo.save(addressModel);
            orderDetailsRepo.save(orderDetailsModel);







            ApiResponse apiResponse = ApiResponse.builder()
                    .message("Order -place successfully")
                    .code(HttpStatus.OK.value())
                    .result("sucess").build();

            return apiResponse;

        }catch(Exception ex){
            log.error("Exception occurred while placing order", ex);

            ApiResponse apiResponse = ApiResponse.builder()
                    .message("Error")
                    .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .result("failed").build();
            return apiResponse;
        }
    }
    @KafkaListener(topics = "payment-response",groupId = "order-service-group")
    void paymentResponse(String json){
        log.info("received msg from kafka for payment status");
        OrderKafkaDTO orderDetails = objectMapper.readValue(json,OrderKafkaDTO.class);
        Optional<OrderDetailsModel>orderOP=orderDetailsRepo.findById(orderDetails.getOrderId());
        if(orderOP.isPresent()){
            OrderDetailsModel order = orderOP.get();
            order.setRemark(order.getRemark());
            order.setOrderStatus(orderDetails.getOrderStatus());
            orderDetailsRepo.save(order);
        }
        log.info("order payment status failed");
    }

}