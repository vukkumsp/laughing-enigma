package com.laughingenigma.notification_service.kafka;

import com.laughingenigma.notification_service.config.KafkaConfig;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.stereotype.Component;

@Component
public class KafkaListenerPauseController {

    private static final String LISTENER_ID =
            KafkaConfig.REGISTRATION_EVENTS_CONSUMER_ID;

    private final KafkaListenerEndpointRegistry registry;

    private boolean pausedByController = false;

    public KafkaListenerPauseController(
            KafkaListenerEndpointRegistry registry) {
        this.registry = registry;
    }

    public synchronized void pauseConsumption() {
        MessageListenerContainer container =
                getListenerContainer();

        if (!pausedByController) {
            container.pause();
            pausedByController = true;

            System.out.println("Kafka consumption paused");
        }
    }

    public synchronized void resumeConsumption() {
        MessageListenerContainer container =
                getListenerContainer();

        if (pausedByController) {
            container.resume();
            pausedByController = false;

            System.out.println("Kafka consumption resumed");
        }
    }

    private MessageListenerContainer getListenerContainer() {
        MessageListenerContainer container =
                registry.getListenerContainer(LISTENER_ID);

        if (container == null) {
            throw new IllegalStateException(
                    "Kafka listener container not found: " + LISTENER_ID
            );
        }

        return container;
    }
}