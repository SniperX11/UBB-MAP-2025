package com.ubb.Domain;

import com.ubb.Observer.Observable;
import com.ubb.Observer.Observer;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class Event extends Entity<Long>{
    private String name;
    private String description;
    private LocalDateTime timestamp;
    private Set<Long> subscribers; //Stocham id urile utilizatorilor abonati la eveniment

    // Observer Pattern ,nu va fi stocat in fisier
    private transient final Observable<EventNotification> observable = new Observable<>();

    public Event (String name,String description){
        this.name = name;
        this.description = description;
        this.timestamp = LocalDateTime.now();
        this.subscribers = new HashSet<>();
    }
  //Constructor pentru incarcarea din fisier
    public Event (String name,String description,LocalDateTime timestamp,Set<Long> subscribers){
        this.name = name;
        this.description = description;
        this.timestamp = timestamp;
        this.subscribers = subscribers;
    }

    public String getName() {
        return name;
    }
    public String getDescription() {
        return description;
    }
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public Set<Long> getSubscribers() {
        return subscribers;
    }


    public void start() {
        System.out.println("Se initiaza evenimentul: " + name);
        notifySubscribers(new EventNotification(
                this,
                null,
                "🔔 Evenimentul '" + this.getName() + "' a inceput!"
        ));
    }


    //Logica Observer Pattern

    public void subscribe(User user){
        if(subscribers.add(user.getId())){
          notifySubscribers(new EventNotification(
                  this,
                  user,
                  "Utilizatorul " + user.getUsername() + " s-a abonat la evenimentul " + this.getName()
          ));
        }
    }

    public void unsubscribe(User user){
        if(subscribers.remove(user.getId())){
            notifySubscribers(new EventNotification(
                    this,
                    user,
                    "Utilizatorul " + user.getUsername() + " s-a dezabonat de la evenimentul " + this.getName()
            ));
        }
    }

    //Metoda pentru adaugarea si eliminarea observerilor(Pentru service-uri)
    public void addObserver(Observer<EventNotification> observer){
        observable.addObserver(observer);
    }
    public void removeObserver(Observer<EventNotification> observer){
        observable.removeObserver(observer);
    }



    protected void notifySubscribers(EventNotification notification){
        observable.notifyObservers(notification);
    }

    @Override
    public String toString() {
        return "Event {" +
                "ID: " + getId() +
                ", Name: '" + name + '\'' +
                ", Description: '" + description + '\'' +
                ", Timestamp: " + timestamp +
                ", Subscribers count: " + subscribers.size() +
                '}';
    }



}
