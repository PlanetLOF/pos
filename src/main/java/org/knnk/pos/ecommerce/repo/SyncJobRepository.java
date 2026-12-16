package org.knnk.pos.ecommerce.repo;
import java.util.List; import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.ecommerce.domain.SyncJob;
public interface SyncJobRepository extends JpaRepository<SyncJob, UUID> { List<SyncJob> findByChannelId(UUID channelId); }
