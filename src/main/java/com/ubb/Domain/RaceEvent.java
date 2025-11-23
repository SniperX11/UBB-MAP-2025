package com.ubb.Domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class RaceEvent extends Event {
    private int numberofbalize;

    public RaceEvent(String name, String description ,int numberofbalize) {
        super(name, description);
        this.numberofbalize = numberofbalize;
    }

    /// Constructor pentru incarcarea din fisier
    public RaceEvent(String name, String description, LocalDateTime timestamp, Set<Long> subscribers, int numberofbalize) {
        super(name, description, timestamp, subscribers);
        this.numberofbalize = numberofbalize;
    }

    public int getNumberofbalize() {
        return numberofbalize;
    }

    public List<RaceResult> runRace(List<Duck> participants, List<Double> buoyDistances) {
        int M_lanes = buoyDistances.size();
        if (M_lanes == 0) {
            this.notifySubscribers(new EventNotification(this, null, "Cursa a fost anulata: nu a fost definita nicio baliza."));
            return new ArrayList<>();
        }

        // 1. Selectam doar ratele care pot inota
        List<Duck> swimmers = participants.stream()
                .filter(d -> d.getTipRata() == TipRata.SWIMMING || d.getTipRata() == TipRata.FLYING_AND_SWIMMING)
                .collect(Collectors.toList());

        // 2. REGULA: Ordonam dupa rezistenta descrescator (r1 > r2 > ... > rm)
        swimmers.sort((d1, d2) -> Double.compare(d2.getRezistenta(), d1.getRezistenta()));

        // 3. Selectam cele mai bune M rate (conform regulii rezistentei)
        List<Duck> selectedDucks = swimmers.stream().limit(M_lanes).collect(Collectors.toList());

        if (selectedDucks.isEmpty()) {
            this.notifySubscribers(new EventNotification(this, null, "Cursa nu a putut incepe: nicio rata inotatoare disponibila"));
            return new ArrayList<>();
        }

        this.notifySubscribers(new EventNotification(this, null, "Cursa '" + getName() + "' a inceput! Participanti: " + selectedDucks.size()));


        List<RaceResult> results = new ArrayList<>();
        int lane = 1;

        // 4. Calculam timpul pentru fiecare participant
        for (Duck duck : selectedDucks) {
            // REGULA: timpul cursei = max(2*dj / vi) pentru toti j
            double maxTimeForDuck = 0.0;
            for (Double distance : buoyDistances) {
                double time = (2 * distance) / duck.getViteza(); // vi si dj
                if (time > maxTimeForDuck) {
                    maxTimeForDuck = time;
                }
            }
            results.add(new RaceResult(duck, maxTimeForDuck, lane));
            lane++;
        }

        this.notifySubscribers(new EventNotification(this, null, "Cursa '" + getName() + "' s-a incheiat! Rezultate:"));
        return results;
    }


    @Override
    public String toString() {
        return "RaceEvent{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", numberofbalize=" + numberofbalize +
                ", subscribers=" + getSubscribers().size() +
                '}';
    }
}
