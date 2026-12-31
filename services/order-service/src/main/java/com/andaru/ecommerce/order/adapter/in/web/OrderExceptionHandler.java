package com.andaru.ecommerce.order.adapter.in.web;

import com.andaru.ecommerce.order.application.EmptyCartException;
import com.andaru.ecommerce.order.application.InventoryRejectedException;
import com.andaru.ecommerce.order.application.NotificationNotFoundException;
import com.andaru.ecommerce.order.application.OrderNotFoundException;
import com.andaru.ecommerce.order.application.OrderNotOwnedException;
import com.andaru.ecommerce.order.application.ShipmentNotFoundException;
import com.andaru.ecommerce.order.application.PaymentUnavailableException;
import com.andaru.ecommerce.order.application.PromotionUnavailableException;
import com.andaru.ecommerce.order.application.ShippingUnavailableException;
import com.andaru.ecommerce.order.application.SagaNotFoundException;
import com.andaru.ecommerce.order.application.SingleSkuCheckoutException;
import com.andaru.ecommerce.order.application.VoucherRejectedException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.util.List;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class OrderExceptionHandler {

	@ExceptionHandler(OrderNotFoundException.class)
	ProblemDetail notFound(OrderNotFoundException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Order Not Found");
		return problem;
	}

	@ExceptionHandler(OrderNotOwnedException.class)
	ProblemDetail notOwned(OrderNotOwnedException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
		problem.setTitle("Order Not Owned");
		return problem;
	}

	@ExceptionHandler(SagaNotFoundException.class)
	ProblemDetail sagaNotFound(SagaNotFoundException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Saga Not Found");
		return problem;
	}

	@ExceptionHandler(ShipmentNotFoundException.class)
	ProblemDetail shipmentNotFound(ShipmentNotFoundException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Shipment Not Found");
		return problem;
	}

	@ExceptionHandler(NotificationNotFoundException.class)
	ProblemDetail notificationNotFound(NotificationNotFoundException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Notification Not Found");
		return problem;
	}

	@ExceptionHandler(EmptyCartException.class)
	ProblemDetail emptyCart(EmptyCartException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
		problem.setTitle("Empty Cart");
		return problem;
	}

	@ExceptionHandler(SingleSkuCheckoutException.class)
	ProblemDetail tooManySkus(SingleSkuCheckoutException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
		problem.setTitle("Single SKU Checkout");
		return problem;
	}

	@ExceptionHandler(InventoryRejectedException.class)
	ProblemDetail rejected(InventoryRejectedException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
		problem.setTitle("Inventory Rejected");
		return problem;
	}

	@ExceptionHandler(VoucherRejectedException.class)
	ProblemDetail voucherRejected(VoucherRejectedException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
		problem.setTitle("Voucher Rejected");
		return problem;
	}

	@ExceptionHandler(PromotionUnavailableException.class)
	ProblemDetail promotionDown(PromotionUnavailableException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, exception.getMessage());
		problem.setTitle("Promotion Unavailable");
		return problem;
	}

	@ExceptionHandler(CallNotPermittedException.class)
	ProblemDetail circuitOpen(CallNotPermittedException exception) {
		var problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.SERVICE_UNAVAILABLE, "inventory-service circuit is open");
		problem.setTitle("Inventory Circuit Open");
		return problem;
	}

	@ExceptionHandler(PaymentUnavailableException.class)
	ProblemDetail paymentDown(PaymentUnavailableException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, exception.getMessage());
		problem.setTitle("Payment Unavailable");
		return problem;
	}

	@ExceptionHandler(ShippingUnavailableException.class)
	ProblemDetail shippingDown(ShippingUnavailableException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, exception.getMessage());
		problem.setTitle("Shipping Unavailable");
		return problem;
	}

	@ExceptionHandler(UnauthorizedWebhookException.class)
	ProblemDetail badWebhookSecret(UnauthorizedWebhookException exception) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "invalid webhook secret");
		problem.setTitle("Unauthorized Webhook");
		return problem;
	}

	@ExceptionHandler(RestClientException.class)
	ProblemDetail downstreamDown(RestClientException exception) {
		var problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_GATEWAY, "a downstream HTTP call failed");
		problem.setTitle("Downstream Unavailable");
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
