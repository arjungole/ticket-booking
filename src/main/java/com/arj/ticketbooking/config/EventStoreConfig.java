package com.arj.ticketbooking.config;

import com.arj.ticketbooking.eventing.EventPublisher;
import com.arj.ticketbooking.eventstore.EventStore;
import com.arj.ticketbooking.eventstore.JdbcEventStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class EventStoreConfig {
    @Bean
    public EventStore eventStore(JdbcTemplate jdbcTemplate, EventPublisher publisher) {
        return new JdbcEventStore(jdbcTemplate, publisher);
    }
}
