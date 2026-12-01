package com.laughingenigma.notification_service.service;

import com.laughingenigma.notification_service.email.EmailSender;
import com.laughingenigma.notification_service.kafka.EmailAdmissionController;
import com.laughingenigma.notification_service.kafka.event.RegistrationCompletedPayload;
import com.laughingenigma.notification_service.kafka.event.RegistrationFailedPayload;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class AsyncEmailNotificationWorker {
    private final EmailSender emailSender;
    private final Semaphore emailSemaphore;
    private final EmailAdmissionController emailAdmissionController;
    private final AtomicInteger activeSmtpRequests = new AtomicInteger(0);

    public AsyncEmailNotificationWorker(EmailSender emailSender, @Qualifier("emailSemaphore") Semaphore emailSemaphore, EmailAdmissionController emailAdmissionController) {
        this.emailSender = emailSender;
        this.emailSemaphore = emailSemaphore;
        this.emailAdmissionController = emailAdmissionController;
    }

    @Async("emailExecutor")
    public void sendRegistrationCompleted(RegistrationCompletedPayload payload) {
        try {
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
        finally {
            emailAdmissionController.release();
        }

    }

    @Async("emailExecutor")
    public void sendRegistrationFailed(RegistrationFailedPayload payload) {
        try {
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
        finally {
            emailAdmissionController.release();
        }
    }

    private void sendEmail(String recipient, String subject, String body) {
        try {
            emailSemaphore.acquire();
            int active = activeSmtpRequests.incrementAndGet();

            try {
                System.out.println(
                        "SMTP START | Active: " + active
                                + " | Thread: " + Thread.currentThread()
                );

                Thread.sleep(5000); // Simulate slow SMTP response

                emailSender.send(recipient, subject, body);
            }
            finally {
                int remaining = activeSmtpRequests.decrementAndGet();
                System.out.println(
                        "SMTP END | Active: " + remaining
                                + " | Thread: " + Thread.currentThread()
                );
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
