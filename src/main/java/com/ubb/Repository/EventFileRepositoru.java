package com.ubb.Repository;

import com.ubb.Domain.Event;
import com.ubb.Domain.RaceEvent;
import com.ubb.Validators.Validator;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Map;
public class EventFileRepositoru extends AbstractFileRepository<Long, Event>{
    public EventFileRepositoru(Validator<Event> validator, String fileName) {
        super(fileName, validator);
    }

    @Override
    protected Event extractEntity(List<String> atributes) {
        //Format: Tip;id;name;description;timpestamp;[subscribers];[specific_attributes]
        // [subscribers] = "id1;id2;id3" (sau gol)
        String type = atributes.get(0);
        Long id = Long.parseLong(atributes.get(1));
        String name = atributes.get(2);
        String description = atributes.get(3);
        LocalDateTime timestamp = LocalDateTime.parse(atributes.get(4));

        Set<Long> subscribers;

        if(atributes.get(5).isEmpty()){
            subscribers = new HashSet<>();
        }else{
            subscribers = Arrays.stream(atributes.get(5).split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toSet());
        }
        Event event;
        if("R".equals(type)){
            //Format R;...;subscribers;numberofbalize
            int numberOfBalize = Integer.parseInt(atributes.get(6));
            event = new RaceEvent(name, description, timestamp, subscribers, numberOfBalize);
        }
        else {
            //Other event types can be added here
            event = new Event(name, description, timestamp, subscribers);
        }
        event.setId(id);
        return event;

    }

    @Override
    protected String createEntityAsString(Event entity) {
        //Format: Tip;id;name;description;timpestamp;[subscribers];[specific_attributes]
        StringBuilder sb = new StringBuilder();

        String subscribers = entity.getSubscribers().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        if(entity instanceof RaceEvent){
            RaceEvent re = (RaceEvent) entity;
            sb.append("R").append(";");
            sb.append(re.getId()).append(";");
            sb.append(re.getName()).append(";");
            sb.append(re.getDescription()).append(";");
            sb.append(re.getTimestamp()).append(";");
            sb.append(subscribers).append(";");
            sb.append(re.getNumberofbalize());

        }
        else {
            //Other event types can be added here
            sb.append("G").append(";");
            sb.append(entity.getId()).append(";");
            sb.append(entity.getName()).append(";");
            sb.append(entity.getDescription()).append(";");
            sb.append(entity.getTimestamp()).append(";");
            sb.append(subscribers);
        }
        return sb.toString();
    }
}
