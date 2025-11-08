package com.ubb.Observer;

import java.util.ArrayList;
import java.util.List;

public class Observable<E>{
    private final List<Observer<E>> observers = new ArrayList<>();

    public void addObserver(Observer<E> e){
        observers.add(e);
    }

    public void removeObserver(Observer<E> e){
        observers.remove(e);
    }

    public void notifyObservers(E event){
        observers.forEach(observer -> observer.update(event));
    }
}
