
package com.apiwatch.event;

import com.apiwatch.entity.AlertEvent;
import com.apiwatch.repository.AlertEventRepository;
import com.apiwatch.service.AlertEmailService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AlertEmailEventListener {

    private static final Logger logger =
            LoggerFactory.getLogger(AlertEmailEventListener.class);

    private static final int MAX_ATTEMPTS = 3;

    private final AlertEmailService alertEmailService;
    private final AlertEventRepository alertEventRepository;

    public AlertEmailEventListener(
            AlertEmailService alertEmailService,
            AlertEventRepository alertEventRepository) {

        this.alertEmailService = alertEmailService;
        this.alertEventRepository = alertEventRepository;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAlertEvent(AlertEventCreatedEvent event) {

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {

            try {
                alertEmailService.sendAlertEmail(event);

                updateDeliveryStatus(
                        event.alertEventId(),
                        "SENT",
                        null
                );

                logger.info(
                        "Alert email sent successfully. Alert ID: {}",
                        event.alertEventId()
                );

                return;

            } catch (Exception exception) {

                logger.error(
                        "Email attempt {} failed for alert ID {}",
                        attempt,
                        event.alertEventId(),
                        exception
                );

                if (attempt == MAX_ATTEMPTS) {
                    updateDeliveryStatus(
                            event.alertEventId(),
                            "FAILED",
                            exception.getMessage()
                    );

                    return;
                }

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();

                    updateDeliveryStatus(
                            event.alertEventId(),
                            "FAILED",
                            "Email retry interrupted"
                    );

                    return;
                }
            }
        }
    }

    private void updateDeliveryStatus(
            Long alertEventId,
            String status,
            String errorMessage) {

        try {
            alertEventRepository.findById(alertEventId)
                    .ifPresent(alertEvent -> {

                        alertEvent.setDeliveryStatus(status);
                        alertEvent.setLastError(
                                errorMessage == null
                                        ? null
                                        : errorMessage.substring(
                                                0,
                                                Math.min(
                                                        errorMessage.length(),
                                                        1000
                                                )
                                        )
                        );

                        alertEventRepository.save(alertEvent);
                    });

        } catch (Exception exception) {
            logger.error(
                    "Could not update delivery status for alert ID {}",
                    alertEventId,
                    exception
            );
        }
    }
}
