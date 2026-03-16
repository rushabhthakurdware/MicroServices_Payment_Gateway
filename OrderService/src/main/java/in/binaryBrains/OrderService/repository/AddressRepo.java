package in.binaryBrains.OrderService.repository;

import in.binaryBrains.OrderService.model.AddressModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressRepo extends JpaRepository<AddressModel,Integer> {

}
