package ru.yandex.practicum.mybank.accounts.config;

import jakarta.persistence.OptimisticLockException;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class OptimisticLockingExceptionHandler {

	@ExceptionHandler({
			ObjectOptimisticLockingFailureException.class,
			OptimisticLockException.class
	})
	@ResponseStatus(HttpStatus.CONFLICT)
	public void handleOptimisticLockingFailure() {
	}

}
