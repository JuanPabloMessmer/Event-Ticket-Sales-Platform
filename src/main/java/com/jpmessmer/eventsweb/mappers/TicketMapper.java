package com.jpmessmer.eventsweb.mappers;

import com.jpmessmer.eventsweb.model.Ticket;
import com.jpmessmer.eventsweb.model.TicketType;
import com.jpmessmer.eventsweb.model.dto.GetTicketResponseDto;
import com.jpmessmer.eventsweb.model.dto.ListTicketResponseDto;
import com.jpmessmer.eventsweb.model.dto.ListTicketTicketTypeResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TicketMapper {

    ListTicketTicketTypeResponseDto toListTicketTicketTypeResponseDto(TicketType ticketType);

    ListTicketResponseDto toListTicketResponseDto(Ticket ticket);


    @Mapping(target = "price", source = "ticket.ticketType.price")
    @Mapping(target = "description", source = "ticket.ticketType.description")
    @Mapping(target = "eventName", source = "ticket.ticketType.event.name")
    @Mapping(target = "eventVenue", source = "ticket.ticketType.event.venue")
    @Mapping(target = "eventStart", source = "ticket.ticketType.event.startTime")
    @Mapping(target = "eventEnd", source = "ticket.ticketType.event.endTime")
    GetTicketResponseDto toGetTicketResponseDto(Ticket ticket);
}
