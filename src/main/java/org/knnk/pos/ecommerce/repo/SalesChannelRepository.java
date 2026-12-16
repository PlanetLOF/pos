package org.knnk.pos.ecommerce.repo;
import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.ecommerce.domain.SalesChannel;
public interface SalesChannelRepository extends JpaRepository<SalesChannel, UUID> {}
