package ec.edu.espe.ms_notificaciones.services;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class LocalEventStore {
    private final List<String> pendingEvents = new ArrayList<>();

    public void storeEvent(String event) {
        pendingEvents.add(event);
    }

    public List<String> getPendingEvents() {
        return new ArrayList<>(pendingEvents);
    }

    public void clearEvents() {
        pendingEvents.clear();
    }
}