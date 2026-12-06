package com.andaru.ecommerce.identity.adapter.in.web;

import com.andaru.ecommerce.identity.application.SellerApplicationNotFoundException;
import com.andaru.ecommerce.identity.domain.IllegalSellerStateException;
import java.util.List;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class IdentityExceptionHandler {

	@ExceptionHandler(SellerApplicationNotFoundException.class)
	ProblemDetail notFound(SellerApplicationNotFoundException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Seller Application Not Found");
		return problem;
	}

	@ExceptionHandler(IllegalSellerStateException.class)
	ProblemDetail conflict(IllegalSellerStateException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
		problem.setTitle("Seller Application Conflict");
		return problem;
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail invalidBody(MethodArgumentNotValidException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
		problem.setTitle("Bad Request");
		problem.setProperty("errors", fieldErrors(exception));
		return problem;
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ProblemDetail badRequest(IllegalArgumentException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
		problem.setTitle("Bad Request");
		return problem;
	}

	private static List<Map<String, String>> fieldErrors(MethodArgumentNotValidException exception) {
		return exception.getBindingResult().getFieldErrors().stream()
				.map(error -> Map.of(
						"field", error.getField(),
						"message", error.getDefaultMessage() != null ? error.getDefaultMessage() : "invalid"))
				.toList();
	}
}
