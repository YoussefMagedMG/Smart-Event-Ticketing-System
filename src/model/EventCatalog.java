package model;

import java.util.ArrayList;

public class EventCatalog {
    private ArrayList<Event> events;

    public EventCatalog() {
        events = new ArrayList<>();
    }

    public Event findByCode(String eventCode) {
        for (Event e : events) {
            if (e.getEventCode().equals(eventCode)) {
                return e;
            }
        }
        return null;
    }

    public void addEvent(Event event) {
        if (findByCode(event.getEventCode()) != null) {
            throw new IllegalArgumentException("Event code already exists");
        }
        events.add(event);
    }

    public ArrayList<Event> getAllEvents() {
        return events;
    }
}