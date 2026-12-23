package com.fabricstore.FabricStore.repo;

import com.fabricstore.FabricStore.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {

	Optional<Item> findBySkuIgnoreCase(String sku);

	List<Item> findByActiveTrueOrderByNameAsc();

	List<Item> findByActiveTrueAndOnlineVisibleTrueOrderByNameAsc();

	@Query("""
			select i from Item i
			where i.active = true and (
			  lower(i.name) like lower(concat('%', :q, '%')) or
			  lower(i.sku) like lower(concat('%', :q, '%')) or
			  lower(coalesce(i.category, '')) like lower(concat('%', :q, '%')) or
			  lower(coalesce(i.fabricType, '')) like lower(concat('%', :q, '%')) or
			  lower(coalesce(i.color, '')) like lower(concat('%', :q, '%')))
			order by i.name
			""")
	List<Item> search(@Param("q") String q);

	@Query("select i from Item i where i.active = true and i.stock <= i.lowStockThreshold order by i.stock")
	List<Item> findLowStock();

	@Query("select distinct i.category from Item i where i.active = true and i.category is not null order by i.category")
	List<String> findCategories();
}
