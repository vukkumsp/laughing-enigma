package com.laughingenigma.notification_service.service;

import com.laughingenigma.notification_service.kafka.EmailAdmissionController;
import com.laughingenigma.notification_service.kafka.event.RegistrationCompletedPayload;
import com.laughingenigma.notification_service.kafka.event.RegistrationFailedPayload;
import org.springframework.stereotype.Service;

import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.Semaphore;

@Service
public class EmailNotificationService {
    private final AsyncEmailNotificationWorker asyncEmailNotificationWorker;
    private final EmailAdmissionController emailAdmissionController;

    public EmailNotificationService(AsyncEmailNotificationWorker asyncEmailNotificationWorker, EmailAdmissionController emailAdmissionController) {
        this.asyncEmailNotificationWorker = asyncEmailNotificationWorker;
        this.emailAdmissionController = emailAdmissionController;
    }

    private void acquireAdmissionPermit() {

        if (!emailAdmissionController.tryAcquire()) {
            throw new RejectedExecutionException(
                    "Email processing capacity exhausted"
            );
        }
    }

    public void sendRegistrationCompleted(RegistrationCompletedPayload payload) {
        acquireAdmissionPermit();
        try {
            asyncEmailNotificationWorker.sendRegistrationCompleted(payload);
        }
        catch (RuntimeException e){
            emailAdmissionController.release();
            throw e;
        }
    }

    public void sendRegistrationFailed(RegistrationFailedPayload payload) {
        acquireAdmissionPermit();
        try {
            asyncEmailNotificationWorker.sendRegistrationFailed(payload);
        }
        catch (RuntimeException e){
            emailAdmissionController.release();
            throw e;
        }
    }
}
