package com.ubb.Validators;

import com.ubb.Domain.Message;

public class MessageValidator implements Validator <Message>{
    @Override
    public void validate(Message Entity) throws ValidationException {
        String errors="";
        if(Entity.getFromId()==null || Entity.getFromId()<=0)
            errors+="FromId invalid!\n";
        if(Entity.getToId()==null || Entity.getToId()<=0)
            errors+="ToId invalid!\n";
        if(Entity.getContent()==null || Entity.getContent().isEmpty())
            errors+="Content invalid!\n";
        if(!errors.isEmpty())
            throw new ValidationException(errors);
    }
}
