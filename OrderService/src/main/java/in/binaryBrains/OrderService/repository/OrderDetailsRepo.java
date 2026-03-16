package in.binaryBrains.OrderService.repository;

import in.binaryBrains.OrderService.model.OrderDetailsModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository

public interface OrderDetailsRepo extends JpaRepository<OrderDetailsModel, UUID> {
}
