package com.fabricstore.FabricStore.repo;

import com.fabricstore.FabricStore.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

	long countByReadFlagFalse();

	List<Notification> findTop100ByOrderByCreatedAtDesc();

	List<Notification> findTop5ByReadFlagFalseOrderByCreatedAtDesc();

	@Modifying
	@Query("update Notification n set n.readFlag = true where n.readFlag = false")
	int markAllRead();
}
