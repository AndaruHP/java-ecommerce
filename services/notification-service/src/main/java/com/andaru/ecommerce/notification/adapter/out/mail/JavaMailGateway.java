package com.andaru.ecommerce.notification.adapter.out.mail;

import com.andaru.ecommerce.notification.application.port.MailGateway;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
class JavaMailGateway implements MailGateway {

	private final JavaMailSender mail;

	JavaMailGateway(JavaMailSender mail) {
		this.mail = mail;
	}

	@Override
	public void send(String to, String subject, String body) {
		var message = new SimpleMailMessage();
		message.setFrom("orders@marketplace.local");
		message.setTo(to);
		message.setSubject(subject);
		message.setText(body);
		mail.send(message);
	}
}
