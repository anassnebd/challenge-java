package com.growhr.users.error;

public class UserNotFoundException extends RuntimeException {

	public UserNotFoundException(String username) {
		super("Utilisateur introuvable: " + username);
	}
}
