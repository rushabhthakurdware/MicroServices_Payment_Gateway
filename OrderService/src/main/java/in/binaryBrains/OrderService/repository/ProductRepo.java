package in.binaryBrains.OrderService.repository;

import in.binaryBrains.OrderService.model.productModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface ProductRepo extends JpaRepository<productModel,Long> {
}
