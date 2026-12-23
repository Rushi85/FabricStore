package com.fabricstore.FabricStore.repo;

import com.fabricstore.FabricStore.domain.OnlineOrder;
import com.fabricstore.FabricStore.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OnlineOrderRepository extends JpaRepository<OnlineOrder, Long> {

	Optional<OnlineOrder> findByOrderNumber(String orderNumber);

	List<OnlineOrder> findAllByOrderByCreatedAtDesc();

	List<OnlineOrder> findByStatusOrderByCreatedAtDesc(OrderStatus status);

	long countByStatusIn(Collection<OrderStatus> statuses);

	long countByOrderNumberStartingWith(String prefix);
}
