package com.fabricstore.FabricStore.repo;

import com.fabricstore.FabricStore.domain.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {

	List<Bill> findByCreatedAtBetweenOrderByCreatedAtAsc(LocalDateTime from, LocalDateTime to);

	List<Bill> findTop50ByOrderByCreatedAtDesc();

	List<Bill> findByCustomerPhoneContainingOrBillNumberContainingIgnoreCaseOrderByCreatedAtDesc(String phone, String billNumber);

	long countByBillNumberStartingWith(String prefix);
}
