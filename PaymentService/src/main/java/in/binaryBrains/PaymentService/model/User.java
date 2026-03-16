package in.binaryBrains.PaymentService.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;

    private String password;
    private String phone;
    private Double balance;
    private Boolean isActive;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;

}
