package io.brillianttiger.bio.datacollector;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.modulith.events.config.EventExternalizationAutoConfiguration;

@SpringBootApplication(
    exclude = EventExternalizationAutoConfiguration.class,
    excludeName = "org.springframework.modulith.events.jpa.JpaEventPublicationAutoConfiguration"
)
public class DataCollectorApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataCollectorApplication.class, args);
    }

}

