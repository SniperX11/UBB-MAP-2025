package com.ubb.Repository;

import com.ubb.Domain.Entity;

//Interfata CRUD (Create, Read, Update, Delete) pentru Repository
//Paramentru <ID> tipul id-ului entitatii
//Paramentru <E> tipul entitatii care extinde Entity<ID>
public interface Repository <ID, E extends Entity<ID>>{
    E findOne(ID id);
    Iterable<E> findAll();
    E save(E entity);
    E delete(ID id);
    E update(E entity);
}
