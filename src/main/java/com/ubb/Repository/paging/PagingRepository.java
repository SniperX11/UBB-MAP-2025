package com.ubb.Repository.paging;

import com.ubb.Domain.Entity;
import com.ubb.Repository.Repository;

public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {
    Page<E> findAll(Pageable pageable);
}
