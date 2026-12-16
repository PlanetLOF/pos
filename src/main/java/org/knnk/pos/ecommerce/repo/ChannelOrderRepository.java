package org.knnk.pos.ecommerce.repo;
import java.util.List; import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.ecommerce.domain.ChannelOrder;
public interface ChannelOrderRepository extends JpaRepository<ChannelOrder, UUID> { List<ChannelOrder> findByChannelId(UUID channelId); }
