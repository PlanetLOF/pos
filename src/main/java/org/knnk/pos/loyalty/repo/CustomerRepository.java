package org.knnk.pos.loyalty.repo;
import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.loyalty.domain.Customer;
public interface CustomerRepository extends JpaRepository<Customer, UUID> {}
