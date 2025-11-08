package com.ubb.Factory;

import com.ubb.Domain.Event;
import com.ubb.Domain.RaceEvent;

import java.util.Locale;

public class EventFactory {
    private static EventFactory instance = null;

    //Singleton
    private EventFactory() {}

    public static EventFactory getInstance() {
        if (instance == null) {
            instance = new EventFactory();
        }
        return instance;
    }

    public Event createEvent(String type , String name , String Description, Object... args) {
        switch (type.toUpperCase()) {
            case "GENERIC":
                return new Event(name, Description);
            case "RACE":
                if (args.length == 0 || !(args[0] instanceof Integer)) {
                    throw new IllegalArgumentException("Race event requires an integer argument for number of balize.");
                }
                int balize = (Integer) args[0];
                return new RaceEvent(name, Description, balize);
            default:
                throw new IllegalArgumentException("Unknown event type: " + type);
        }

    }
}
