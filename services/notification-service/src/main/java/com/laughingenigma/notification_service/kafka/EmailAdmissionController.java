package com.laughingenigma.notification_service.kafka;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.concurrent.Semaphore;

@Component
public class EmailAdmissionController {

    private final Semaphore emailAdmissionSemaphore;
    private final KafkaListenerPauseController kafkaListenerPauseController;

    public EmailAdmissionController(
            @Qualifier("emailAdmissionSemaphore") Semaphore emailAdmissionSemaphore,
            KafkaListenerPauseController kafkaListenerPauseController) {

        this.emailAdmissionSemaphore = emailAdmissionSemaphore;
        this.kafkaListenerPauseController = kafkaListenerPauseController;
    }

    public synchronized boolean tryAcquire() {

        if (!emailAdmissionSemaphore.tryAcquire()) {
            return false;
        }

        if (emailAdmissionSemaphore.availablePermits() == 0) {
            kafkaListenerPauseController.pauseConsumption();
        }

        return true;
    }

    public synchronized void release() {

        emailAdmissionSemaphore.release();

        kafkaListenerPauseController.resumeConsumption();
    }
}
