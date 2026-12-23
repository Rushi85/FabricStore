package com.fabricstore.FabricStore.repo;

import com.fabricstore.FabricStore.domain.MessageLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageLogRepository extends JpaRepository<MessageLog, Long> {

	List<MessageLog> findTop200ByOrderByCreatedAtDesc();
}
