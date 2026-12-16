package com.andaru.ecommerce.notification.adapter.in.web;

import com.andaru.ecommerce.notification.application.DeliveryNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class NotificationExceptionHandler {

	@ExceptionHandler(DeliveryNotFoundException.class)
	ProblemDetail notFound(DeliveryNotFoundException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Delivery Not Found");
		return problem;
	}
}
