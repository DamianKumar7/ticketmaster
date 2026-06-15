package com.example.event_service.Controller;

import com.example.event_service.Entity.Event;
import com.example.event_service.Service.EventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;


@Slf4j
@Controller
public class EventController {

    @Autowired
    EventService eventService;

    @QueryMapping("getEvent")
    public Event get(@Argument String eventId){
        Event event =  eventService.getEvent(eventId);
        if(event == null){
            //TO-DO change with error handler
            log.error("No event Found");
        }
        return event;
    }

    @QueryMapping("allEvents")
    public List<Event> get(){
        return eventService.returnAll();
    }

    @QueryMapping("viewMyEvents")
    public List<Event> getMyEvents(@Argument String organiserId){
        return eventService.getMyOrganisedEvents(organiserId);
    }

}
