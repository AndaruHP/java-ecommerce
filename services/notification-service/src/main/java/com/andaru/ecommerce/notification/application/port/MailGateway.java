package com.andaru.ecommerce.notification.application.port;

public interface MailGateway {

	void send(String to, String subject, String body);
}
