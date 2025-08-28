package com.jpmessmer.eventsweb.controllers;


import com.jpmessmer.eventsweb.mappers.EventMapper;
import com.jpmessmer.eventsweb.model.Event;
import com.jpmessmer.eventsweb.model.dto.*;
import com.jpmessmer.eventsweb.model.requests.CreateEventRequest;
import com.jpmessmer.eventsweb.model.requests.UpdateEventRequest;
import com.jpmessmer.eventsweb.services.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/events")
@RequiredArgsConstructor
@Slf4j
public class EventController {

    private final EventMapper eventMapper;
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<CreateEventResponseDto> createEvent(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateEventRequestDto dto) {

        log.info("[CTRL][CREATE] DTO in -> startTime={}, endTime={}, salesStart={}, salesEnd={}",
                dto.getStartTime(), dto.getEndTime(), dto.getSalesStart(), dto.getSalesEnd());

        CreateEventRequest req = eventMapper.eventFromDto(dto);
        log.info("[CTRL][CREATE] Mapped req -> startTime={}, endTime={}, salesStart={}, salesEnd={}",
                req.getStartTime(), req.getEndTime(), req.getSalesStart(), req.getSalesEnd());

        UUID userId = parseUserId(jwt);
        Event created = eventService.createEvent(userId, req);

        log.info("[CTRL][CREATE] Saved entity -> startTime={}, endTime={}, salesStart={}, salesEnd={}",
                created.getStartTime(), created.getEndTime(), created.getSalesStart(), created.getSalesEnd());

        return new ResponseEntity<>(eventMapper.toDto(created), HttpStatus.CREATED);
    }


    @GetMapping
    public ResponseEntity<Page<ListEventResponseDto>> listEvents(
            @AuthenticationPrincipal Jwt jwt, Pageable pageable
    ){
        UUID userId = parseUserId(jwt);
        Page<Event> events = eventService.listEventsForOrganizer(userId, pageable);
        return ResponseEntity.ok(
                events.map(eventMapper::toListEventResponseDto));

    }

    @GetMapping("/{eventId}")
    public ResponseEntity<GetEventDetailsResponseDto> getEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID eventId
    ) {
        UUID userId = parseUserId(jwt);
        return ResponseEntity.ok(
                eventMapper.toGetEventDetailsResponseDto(
                        eventService.getEventForOrganizer(userId, eventId)
                )
        );
    }


    private UUID parseUserId(Jwt jwt){
        return UUID.fromString(jwt.getSubject());
    }


    @PutMapping("/{eventId}")
    public ResponseEntity<UpdateEventResponseDto> updateEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID eventId,
            @Valid
            @RequestBody UpdateEventRequestDto updateEventRequestDto){

        UpdateEventRequest updateEventRequest = eventMapper.fromDto(updateEventRequestDto);
        UUID userId = parseUserId(jwt);

        Event updatedEvent = eventService.updateEventForOrganizer(userId, eventId, updateEventRequest);

        UpdateEventResponseDto updateEventResponseDto = eventMapper.toUpdateEventResponseDto(updatedEvent);

        return ResponseEntity.ok(updateEventResponseDto );

    }

    @DeleteMapping(path = "/{eventId}")
    public ResponseEntity<Void> deleteEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID eventId
    ){
      UUID userId = parseUserId(jwt);
      eventService.deleteEventForOrganizer(userId, eventId);
      return ResponseEntity.noContent().build();
    }
}
