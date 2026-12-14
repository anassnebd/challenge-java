package com.growhr.users.error;

public class InvalidCredentialsException extends RuntimeException {

	public InvalidCredentialsException() {
		super("Identifiants invalides");
	}
}
