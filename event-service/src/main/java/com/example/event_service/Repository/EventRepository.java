package com.example.event_service.Repository;

import com.example.event_service.Entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, String> {

    @Query("select e from Event e where e.organizer.id = :organiserId")
    List<Event> findByOrganiserId(@Param("organiserId") String organiserId);

    @Query("""
            select e from Event e
            where lower(e.eventName) like lower(concat('%', :query, '%'))
               or lower(e.eventDescription) like lower(concat('%', :query, '%'))
            """)
    List<Event> search(@Param("query") String query);
}
