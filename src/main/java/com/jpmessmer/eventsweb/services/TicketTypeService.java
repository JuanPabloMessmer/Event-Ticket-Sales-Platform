package com.jpmessmer.eventsweb.services;


import com.jpmessmer.eventsweb.model.Ticket;

import java.util.UUID;

public interface TicketTypeService {

        Ticket purchaseTicket(UUID userId, UUID ticketTypeId);
}
