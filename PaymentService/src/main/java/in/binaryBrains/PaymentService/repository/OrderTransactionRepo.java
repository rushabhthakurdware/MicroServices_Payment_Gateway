package in.binaryBrains.PaymentService.repository;

import in.binaryBrains.PaymentService.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrderTransactionRepo extends JpaRepository<Transaction, UUID> {
}
