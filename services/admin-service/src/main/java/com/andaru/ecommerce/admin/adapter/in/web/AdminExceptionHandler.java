package com.andaru.ecommerce.admin.adapter.in.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class AdminExceptionHandler {

	@ExceptionHandler(RestClientResponseException.class)
	ProblemDetail upstream(RestClientResponseException exception) {
		HttpStatusCode status = exception.getStatusCode();
		var problem = ProblemDetail.forStatusAndDetail(
				status.is4xxClientError() ? status : HttpStatus.BAD_GATEWAY, exception.getStatusText());
		problem.setTitle("Upstream Error");
		return problem;
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ProblemDetail badRequest(IllegalArgumentException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
		problem.setTitle("Bad Request");
		return problem;
	}
}
