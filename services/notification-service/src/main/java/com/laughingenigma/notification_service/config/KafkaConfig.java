package com.laughingenigma.notification_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;

@Configuration
public class KafkaConfig {
    public static final String REGISTRATION_EVENTS_TOPIC = "registration-events";
    public static final String NOTIFICATION_SERVICE_GROUP_ID = "notification-service";

    public static final String REGISTRATION_COMPLETED = "RegistrationCompleted";
    public static final String REGISTRATION_FAILED = "RegistrationFailed";

    public static final String REGISTRATION_EVENTS_CONSUMER_ID = "registrationEventsListener";

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Object, Object>
            notificationKafkaListenerContainerFactory(ConsumerFactory<Object, Object> consumerFactory) {

        var factory =
                new ConcurrentKafkaListenerContainerFactory<Object, Object>();

        factory.setConsumerFactory(consumerFactory);

        factory.getContainerProperties().setPauseImmediate(true);

        return factory;
    }
}
