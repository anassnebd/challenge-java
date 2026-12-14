package com.growhr.users.repo;

import com.growhr.users.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserAccount, Long> {

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByUsernameIgnoreCase(String username);

	Optional<UserAccount> findByUsernameIgnoreCase(String username);

	Optional<UserAccount> findByEmailIgnoreCase(String email);

	Optional<UserAccount> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
}
