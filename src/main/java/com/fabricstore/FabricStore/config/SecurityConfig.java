package com.fabricstore.FabricStore.config;

import com.fabricstore.FabricStore.repo.AppUserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/shop", "/shop/**", "/login", "/css/**", "/js/**", "/favicon.ico", "/error", "/hello", "/health", "/actuator/health").permitAll()
				.requestMatchers("/reports/**", "/messages/**", "/users/**", "/items/*/delete").hasRole("ADMIN")
				.anyRequest().authenticated())
			.formLogin(form -> form
				.loginPage("/login")
				.defaultSuccessUrl("/dashboard", true)
				.permitAll())
			.logout(logout -> logout
				.logoutSuccessUrl("/login?logout")
				.permitAll());
		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	UserDetailsService userDetailsService(AppUserRepository users) {
		return username -> users.findByUsernameIgnoreCase(username)
			.map(u -> User.withUsername(u.getUsername())
				.password(u.getPasswordHash())
				.roles(u.getRole().name())
				.disabled(!u.isEnabled())
				.build())
			.orElseThrow(() -> new UsernameNotFoundException(username));
	}
}
