package com.laughingenigma.notification_service.service;

import com.laughingenigma.notification_service.email.EmailSender;
import com.laughingenigma.notification_service.kafka.event.RegistrationCompletedPayload;
import com.laughingenigma.notification_service.kafka.event.RegistrationFailedPayload;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.Semaphore;

@Service
public class EmailNotificationService {
    private final EmailSender emailSender;
    private final Semaphore emailSemaphore;

    public EmailNotificationService(EmailSender emailSender, Semaphore emailSemaphore) {
        this.emailSender = emailSender;
        this.emailSemaphore = emailSemaphore;
    }

    @Async("emailExecutor")
    public void sendRegistrationCompleted(RegistrationCompletedPayload payload) {

        String threadName =
                Thread.currentThread().toString();

        System.out.println(
                "Email processing thread: " +
                        Thread.currentThread()
        );

        System.out.println(
                "START | Registration: " +
                        payload.registrationId() +
                        " | Thread: " + threadName
        );

        String subject = "Registration Confirmed";

        String body = """
                Your registration has been confirmed.

                Event: %s
                Start: %s
                End: %s
                """.formatted(
                        payload.event().name(),
                        payload.event().startTime(),
                        payload.event().endTime()
                );

        sendEmail(
                payload.email(),
                subject,
                body
        );

        System.out.println(
                "END | Registration: " +
                        payload.registrationId() +
                        " | Thread: " + threadName
        );
    }

    @Async("emailExecutor")
    public void sendRegistrationFailed(RegistrationFailedPayload payload) {

        String threadName =
                Thread.currentThread().toString();

        System.out.println(
                "Email processing thread: " +
                        Thread.currentThread()
        );

        System.out.println(
                "START | Registration: " +
                        payload.registrationId() +
                        " | Thread: " + threadName
        );

        String subject = "Registration Failed";

        String body = """
                Your registration has been failed.
        
                Event: %s
                Reason: %s
                """.formatted(
                payload.event().name(),
                payload.reason()
        );

        sendEmail(
                payload.email(),
                subject,
                body
        );

        System.out.println(
                "END | Registration: " +
                        payload.registrationId() +
                        " | Thread: " + threadName
        );
    }

    private void sendEmail(String recipient, String subject, String body) {
        try {
            emailSemaphore.acquire();
            try {
                emailSender.send(recipient, subject, body);
            }
            finally {
                emailSemaphore.release();
            }
        }
        catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Email processing interrupted.",
                    e
            );
        }
    }
}
