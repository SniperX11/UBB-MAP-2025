package com.ubb.Service;

import com.ubb.Domain.Event;
import com.ubb.Domain.EventNotification;
import com.ubb.Domain.User;
import com.ubb.Factory.EventFactory;
import com.ubb.Observer.Observer;
import com.ubb.Repository.Repository;

import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.StreamSupport;


public class EventService implements Observer <EventNotification> {

    private final Repository<Long, Event> eventRepo;
    private final Repository<Long,User> userRepo;
    private final EventFactory eventFactory;
    private final AtomicLong idCounter = new AtomicLong(0);

    public EventService(Repository<Long, Event> eventRepo, Repository<Long, User> userRepo, EventFactory eventFactory) {
        this.eventRepo = eventRepo;
        this.userRepo = userRepo;
        this.eventFactory = eventFactory;
        this.idCounter.set(StreamSupport.stream(eventRepo.findAll().spliterator(), false)
                .map(Event::getId)
                .max(Long::compare)
                .orElse(0L));

        //Ne abonam la evenimentele existente incarcate din fisier
        // astfel incat sa primim notificari pentru ele
        eventRepo.findAll().forEach(event -> event.addObserver(this));
    }



    private Long getNextId() {
        return idCounter.incrementAndGet();
    }

    public Event createEvent(String type,String name,String description,Object... params){
        Event event = eventFactory.createEvent(type,name,description,params);

        Long id = getNextId();
        event.setId(id);

        //Ne abonam la eveniment pentru a primi notificari
        event.addObserver(this);

        return eventRepo.save(event);
    }

    public Event deleteEvent(Long id) {
        Event event = eventRepo.findOne(id);
        if(event != null){
            //Daca evenimentul a fost sters, ne dezabonam de la el
            event.removeObserver(this);
            return eventRepo.delete(id);
        }
        return null;
    }

    public Iterable<Event> getAllEvents(){
        return eventRepo.findAll();
    }

    public Event findEventById(Long id){
        return eventRepo.findOne(id);
    }

    public void subscribeUserToEvent(Long eventId, Long userId){
        Event event = eventRepo.findOne(eventId);
        User user = userRepo.findOne(userId);

        if(event == null){
            throw new IllegalArgumentException("Evenimentul nu exista");
        }
        if(user == null){
            throw new IllegalArgumentException("Utilizatorul nu exista");
        }
        event.subscribe(user);
        eventRepo.update(event); // Salvam starea (lista de subscriberi actualizata)
    }


    public void unsubscribeUserFromEvent(Long eventId, Long userId){
        Event event = eventRepo.findOne(eventId);
        User user = userRepo.findOne(userId);

        if(event == null){
            throw new IllegalArgumentException("Evenimentul nu exista");
        }
        if(user == null){
            throw new IllegalArgumentException("Utilizatorul nu exista");
        }
        event.unsubscribe(user);
        eventRepo.update(event); // Salvam starea (lista de subscriberi actualizata)
    }


    ///  Observer method
    ///  Notifica utilizatorii abonati la un eveniment atunci cand acesta are loc
    @Override
    public void update(EventNotification eventData) {
        System.out.println("Notificare eveniment: " + eventData.getMessage());
    }
}
