package com.jpmessmer.eventsweb.services;


import com.jpmessmer.eventsweb.model.Event;
import com.jpmessmer.eventsweb.model.requests.CreateEventRequest;
import com.jpmessmer.eventsweb.model.requests.UpdateEventRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface EventService {

    Event createEvent(UUID organizerId, CreateEventRequest event);

    Page<Event> listEventsForOrganizer(UUID organizerId, Pageable pageable);

    Event getEventForOrganizer(UUID organizerId, UUID id);

    Event updateEventForOrganizer(UUID organizerId, UUID id, UpdateEventRequest event);

    void deleteEventForOrganizer(UUID organizerId, UUID id);

    Page<Event> listPublishedEvents(Pageable pageable);

    Page<Event> searchPublishedEvents(String query,Pageable pageable);

    Event getPublishedEvent(UUID id);
}
