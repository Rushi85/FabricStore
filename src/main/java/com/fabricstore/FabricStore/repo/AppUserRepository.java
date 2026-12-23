package com.fabricstore.FabricStore.repo;

import com.fabricstore.FabricStore.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByUsernameIgnoreCase(String username);

	boolean existsByUsernameIgnoreCase(String username);

	long countByRole(AppUser.Role role);

	List<AppUser> findAllByOrderByUsernameAsc();
}
