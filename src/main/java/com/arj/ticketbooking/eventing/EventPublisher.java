package com.arj.ticketbooking.eventing;

import java.util.List;

public interface EventPublisher {
    void publish(List<Object> events);
}
