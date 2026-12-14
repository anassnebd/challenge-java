package com.growhr.users.service;

import com.growhr.users.domain.UserAccount;
import com.growhr.users.dto.UserProfileResponse;
import com.growhr.users.error.UserNotFoundException;
import com.growhr.users.repo.UserRepository;
import com.growhr.users.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class UserProfileService {

	private final UserRepository userRepository;

	public UserProfileService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public UserProfileResponse currentProfile(UserPrincipal principal) {
		return UserProfileResponse.from(principal.getUser());
	}

	public UserProfileResponse profileByUsername(UserPrincipal principal, String username) {
		UserAccount current = principal.getUser();
		boolean admin = "admin".equalsIgnoreCase(current.getRole());
		boolean self = current.getUsername().equalsIgnoreCase(username);
		if (!admin && !self) {
			throw new AccessDeniedException("Accès refusé");
		}
		UserAccount target = userRepository.findByUsernameIgnoreCase(username)
				.orElseThrow(() -> new UserNotFoundException(username));
		return UserProfileResponse.from(target);
	}
}
