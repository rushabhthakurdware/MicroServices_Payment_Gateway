package in.binaryBrains.PaymentService.repository;

import in.binaryBrains.PaymentService.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
    public interface UserRepo extends JpaRepository<User,Long>{

    }


