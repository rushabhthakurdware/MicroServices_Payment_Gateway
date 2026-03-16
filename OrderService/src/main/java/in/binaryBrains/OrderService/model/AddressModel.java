package in.binaryBrains.OrderService.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
//@NoArgsConstructor
public class AddressModel {
    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)

    Integer id;
    String plot_no;
    String addressLine1;
    String addressLine2;
    String pincode;
    String state;
    String city;
    String mobile_no;
}
