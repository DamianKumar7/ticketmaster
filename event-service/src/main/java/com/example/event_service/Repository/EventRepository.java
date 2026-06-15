package com.example.event_service.Repository;

import com.example.event_service.Entity.Event;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, String> {

    @Override
    @Cacheable(value = "eventCache", key = "#id")
    Optional<Event> findById(String id);

    List<Event> findByOrganiserId(String organiserId);

    @Query("""
            select e from Event e
            where lower(e.eventName) like lower(concat('%', :query, '%'))
               or lower(e.eventDescription) like lower(concat('%', :query, '%'))
            """)
    List<Event> search(@Param("query") String query);
}
