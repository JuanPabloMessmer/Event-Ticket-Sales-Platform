package com.jpmessmer.eventsweb.services.impl;


import com.jpmessmer.eventsweb.exceptions.EventNotFoundException;
import com.jpmessmer.eventsweb.exceptions.TicketTypeNotFoundException;
import com.jpmessmer.eventsweb.exceptions.UpdateEventException;
import com.jpmessmer.eventsweb.exceptions.UserNotFoundException;
import com.jpmessmer.eventsweb.model.Event;
import com.jpmessmer.eventsweb.model.TicketType;
import com.jpmessmer.eventsweb.model.User;
import com.jpmessmer.eventsweb.model.enums.EventStatusEnum;
import com.jpmessmer.eventsweb.model.requests.CreateEventRequest;
import com.jpmessmer.eventsweb.model.requests.UpdateEventRequest;
import com.jpmessmer.eventsweb.model.requests.UpdateTicketTypeRequest;
import com.jpmessmer.eventsweb.repositories.EventRepository;
import com.jpmessmer.eventsweb.repositories.UserRepository;
import com.jpmessmer.eventsweb.services.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class EventServiceImpl implements EventService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @Override
    public Event createEvent(UUID organizerId, CreateEventRequest request) {
        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new UserNotFoundException(
                        "User with ID '%s' not found".formatted(organizerId)
                ));

        Event event = new Event();
        event.setName(request.getName());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setVenue(request.getVenue());
        event.setSalesStart(request.getSalesStart());
        event.setSalesEnd(request.getSalesEnd());
        event.setStatus(request.getStatus());
        event.setOrganizer(organizer);

        // map ticket types
        request.getTicketTypes().forEach(ticketTypeReq -> {
            TicketType ticketType = new TicketType();
            ticketType.setName(ticketTypeReq.getName());
            ticketType.setPrice(ticketTypeReq.getPrice());
            ticketType.setDescription(ticketTypeReq.getDescription());
            ticketType.setTotalAvailable(ticketTypeReq.getTotalAvailable());
            ticketType.setEvent(event);
            event.getTicketTypes().add(ticketType);
        });

        Event saved = eventRepository.save(event);
        log.info("Created event '{}' ({}) for organizer {}", saved.getName(), saved.getId(), organizerId);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> listEventsForOrganizer(UUID organizerId, Pageable pageable) {
        return eventRepository.findByOrganizerId(organizerId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Event getEventForOrganizer(UUID organizerId, UUID eventId) {
        return eventRepository.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new EventNotFoundException(
                        "Event with ID '%s' not found for organizer '%s'".formatted(eventId, organizerId)
                ));
    }

    @Override
    public Event updateEventForOrganizer(UUID organizerId, UUID eventId, UpdateEventRequest request) {
        if (!eventId.equals(request.getId())) {
            throw new UpdateEventException("Event ID mismatch");
        }

        Event existingEvent = getEventForOrganizer(organizerId, eventId);

        existingEvent.setName(request.getName());
        existingEvent.setStartTime(request.getStartTime());
        existingEvent.setEndTime(request.getEndTime());
        existingEvent.setVenue(request.getVenue());
        existingEvent.setSalesStart(request.getSalesStart());
        existingEvent.setSalesEnd(request.getSalesEnd());
        existingEvent.setStatus(request.getStatus());

        // Handle ticket types (update, add, delete)
        Map<UUID, TicketType> existingMap = existingEvent.getTicketTypes()
                .stream()
                .collect(Collectors.toMap(TicketType::getId, Function.identity()));

        Set<UUID> requestIds = request.getTicketTypes().stream()
                .map(UpdateTicketTypeRequest::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // remove ticket types not in request
        existingEvent.getTicketTypes().removeIf(tt -> !requestIds.contains(tt.getId()));

        for (UpdateTicketTypeRequest ttReq : request.getTicketTypes()) {
            if (ttReq.getId() == null) {
                // new ticket type
                TicketType newType = new TicketType();
                newType.setName(ttReq.getName());
                newType.setDescription(ttReq.getDescription());
                newType.setPrice(ttReq.getPrice());
                newType.setTotalAvailable(ttReq.getTotalAvailable());
                newType.setEvent(existingEvent);
                existingEvent.getTicketTypes().add(newType);
            } else {
                TicketType existing = existingMap.get(ttReq.getId());
                if (existing == null) {
                    throw new TicketTypeNotFoundException("TicketType with ID '%s' not found".formatted(ttReq.getId()));
                }
                existing.setName(ttReq.getName());
                existing.setDescription(ttReq.getDescription());
                existing.setPrice(ttReq.getPrice());
                existing.setTotalAvailable(ttReq.getTotalAvailable());
            }
        }

        Event updated = eventRepository.save(existingEvent);
        log.info("Updated event '{}' ({}) for organizer {}", updated.getName(), updated.getId(), organizerId);
        return updated;
    }

    @Override
    public void deleteEventForOrganizer(UUID organizerId, UUID eventId) {
        Event event = getEventForOrganizer(organizerId, eventId);
        eventRepository.delete(event);
        log.info("Deleted event '{}' ({}) for organizer {}", event.getName(), event.getId(), organizerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> listPublishedEvents(Pageable pageable) {
        return eventRepository.findByStatus(EventStatusEnum.PUBLISHED, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> searchPublishedEvents(String query, Pageable pageable) {
        return eventRepository.searchEvents(query, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Event getPublishedEvent(UUID eventId) {
        return eventRepository.findByIdAndStatus(eventId, EventStatusEnum.PUBLISHED)
                .orElseThrow(() -> new EventNotFoundException(
                        "Published event with ID '%s' not found".formatted(eventId)
                ));
    }
}
