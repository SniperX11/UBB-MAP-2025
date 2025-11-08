package com.ubb.Validators;

import com.ubb.Domain.Event;
import com.ubb.Domain.RaceEvent;

public class EventValidator implements Validator<Event> {
    @Override
    public void validate(Event entity) throws ValidationException {
        String errors = "";
        if(entity.getName() == null || entity.getName().trim().isEmpty()){
            errors += "Numele evenimentului nu poate fi null sau gol.\n";
        }
        if(entity instanceof RaceEvent){
            if(((RaceEvent) entity).getNumberofbalize()<=0){
                errors += "Numarul de balize trebuie sa fie pozitiv.\n";
            }
        }
        if(!errors.isEmpty()){
            throw new ValidationException(errors);
        }
    }
}
