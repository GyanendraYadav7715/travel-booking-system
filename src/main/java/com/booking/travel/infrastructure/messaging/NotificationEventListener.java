package com.booking.travel.infrastructure.messaging;

import com.booking.travel.domain.model.PaymentSuccessEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationEventListener {

    @Async
    @EventListener
    public void handlePaymentSuccess(PaymentSuccessEvent event) {
        log.info("ASYNC EVENT RECEIVED: Payment successful for booking {}. Sending confirmation email/SMS...", event.getBookingId());
        try {
            // Simulate network delay for notification
            Thread.sleep(2000);
            log.info("Confirmation email sent for booking {}.", event.getBookingId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Error sending notification for booking {}", event.getBookingId(), e);
        }
    }
}
