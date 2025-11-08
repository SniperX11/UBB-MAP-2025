package com.ubb.Domain;

public class EventNotification {
    private final Event event;
    private final User userTrigger;
    private final String message;

    public EventNotification(Event event, User userTrigger, String message) {
        this.event = event;
        this.userTrigger = userTrigger;
        this.message = message;
    }
    public Event getEvent() {
        return event;
    }
    public User getUserTrigger() {
        return userTrigger;
    }
    public String getMessage() {
        return message;
    }
    @Override
    public String toString() {
        return "EventNotification{" +
                "event=" + event +
                ", userTrigger=" + userTrigger +
                ", message='" + message + '\'' +
                '}';
    }
}
