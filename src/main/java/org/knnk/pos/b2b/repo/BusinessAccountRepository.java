package org.knnk.pos.b2b.repo;
import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.b2b.domain.BusinessAccount;
public interface BusinessAccountRepository extends JpaRepository<BusinessAccount, UUID> {  }
