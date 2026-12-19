
package com.apiwatch.service;

import com.apiwatch.event.AlertEventCreatedEvent;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class AlertEmailService {

    private final JavaMailSender mailSender;

    public AlertEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendAlertEmail(AlertEventCreatedEvent event) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(event.recipientEmail());

        if ("DOWN".equals(event.eventType())) {
            message.setSubject(
                    "API Watch Alert: API is DOWN"
            );

            message.setText(
                    "Your monitored API is DOWN.\n\n"
                    + "API Name: " + event.apiName() + "\n"
                    + "API URL: " + event.apiUrl() + "\n"
                    + "Detected At: " + event.startedAt() + "\n\n"
                    + "API Watch Monitoring System"
            );

        } else if ("RECOVERY".equals(event.eventType())) {
            message.setSubject(
                    "API Watch Recovery: API is UP"
            );

            message.setText(
                    "Your monitored API has recovered.\n\n"
                    + "API Name: " + event.apiName() + "\n"
                    + "API URL: " + event.apiUrl() + "\n"
                    + "Recovered At: " + event.startedAt() + "\n"
                    + "Downtime: "
                    + event.downtimeSeconds() + " seconds\n\n"
                    + "API Watch Monitoring System"
            );

        } else {
            throw new IllegalArgumentException(
                    "Unsupported alert event type: "
                    + event.eventType()
            );
        }

        mailSender.send(message);
    }
}

