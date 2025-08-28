package com.jpmessmer.eventsweb.mappers;


import com.jpmessmer.eventsweb.model.Event;
import com.jpmessmer.eventsweb.model.TicketType;
import com.jpmessmer.eventsweb.model.dto.*;
import com.jpmessmer.eventsweb.model.requests.CreateEventRequest;
import com.jpmessmer.eventsweb.model.requests.CreateTicketTypeRequest;
import com.jpmessmer.eventsweb.model.requests.UpdateEventRequest;
import com.jpmessmer.eventsweb.model.requests.UpdateTicketTypeRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {
    CreateTicketTypeRequest fromDto(CreateTicketTypeRequestDto dto);
    @Mappings({
            @Mapping(target = "startTime", source = "startTime"),
            @Mapping(target = "endTime", source = "endTime"),
            @Mapping(target = "salesStart", source = "salesStart"),
            @Mapping(target = "salesEnd", source = "salesEnd")
    })
    CreateEventRequest eventFromDto(CreateEventRequestDto dto);

    CreateEventResponseDto toDto(Event event);

    ListEventsTicketTypesResponseDto toDto(TicketType ticketType);

    ListEventResponseDto toListEventResponseDto(Event event);

    GetEventDetailsTicketTypesResponseDto toGetEventDetailsTicketTypeResponseDto(TicketType ticketType);

    GetEventDetailsResponseDto toGetEventDetailsResponseDto(Event event);

    UpdateTicketTypeRequest fromDto(UpdateTicketTypeRequestDto updateTicketTypeRequestDto);

    UpdateEventRequest fromDto(UpdateEventRequestDto updateEventRequestDto);

    UpdateTicketTypeResponseDto toUpdateTicketTypeResponseDto(TicketType ticketType);

    UpdateEventResponseDto toUpdateEventResponseDto(Event event);

    ListPublishedEventResponseDto toListPublishedEventResponseDto(Event event);

    GetPublishedEventDetailsResponseDto toGetPublishedEventDetailsResponseDto(Event event);

    GetPublishedEventDetailsTicketTypesResponseDto toGetPublishedEventDetailsTicketTypesResponseDto(TicketType ticketType);


}
