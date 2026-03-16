package in.binaryBrains.PaymentService.dto;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private BigDecimal balance;
    private Boolean isActive;




}
