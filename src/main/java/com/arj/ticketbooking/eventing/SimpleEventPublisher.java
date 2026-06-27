package com.arj.ticketbooking.eventing;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Component
public class SimpleEventPublisher implements EventPublisher {
    private final List<Consumer<Object>> handlers = new ArrayList<>();

    public void registerHandler(Consumer<Object> handler) {
        handlers.add(handler);
    }

    @Override
    public void publish(List<Object> events) {
        for (Object e : events) {
            for (Consumer<Object> h : handlers) {
                try {
                    h.accept(e);
                } catch (Exception ex) {
                    // log and continue; in production consider retry/outbox
                    ex.printStackTrace();
                }
            }
        }
    }
}
