package com.jpmessmer.eventsweb.services.impl;

import com.jpmessmer.eventsweb.exceptions.TicketSoldOutException;
import com.jpmessmer.eventsweb.exceptions.TicketTypeNotFoundException;
import com.jpmessmer.eventsweb.exceptions.UserNotFoundException;
import com.jpmessmer.eventsweb.model.Ticket;
import com.jpmessmer.eventsweb.model.TicketType;
import com.jpmessmer.eventsweb.model.User;
import com.jpmessmer.eventsweb.model.enums.TicketStatusEnum;
import com.jpmessmer.eventsweb.repositories.TicketRepository;
import com.jpmessmer.eventsweb.repositories.TicketTypeRepository;
import com.jpmessmer.eventsweb.repositories.UserRepository;
import com.jpmessmer.eventsweb.services.QrCodeService;
import com.jpmessmer.eventsweb.services.TicketTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketTypeServiceImpl implements TicketTypeService {

    private final UserRepository userRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final TicketRepository ticketRepository;
    private final QrCodeService qrCodeService;

    @Override
    @Transactional
    public Ticket purchaseTicket(UUID userId, UUID ticketTypeId) {
        // Validate user
        User user = userRepository.findById(userId).orElseThrow(() ->
                new UserNotFoundException("User with ID '%s' not found".formatted(userId))
        );

        // Lock the ticket type to prevent overselling in concurrent transactions
        TicketType ticketType = ticketTypeRepository.findByIdWithLock(ticketTypeId).orElseThrow(() ->
                new TicketTypeNotFoundException("TicketType with ID '%s' not found".formatted(ticketTypeId))
        );

        // Check availability
        int purchasedTickets = ticketRepository.countByTicketTypeId(ticketType.getId());
        if (purchasedTickets >= ticketType.getTotalAvailable()) {
            log.warn("User {} attempted to purchase ticket type {} but it is sold out", userId, ticketTypeId);
            throw new TicketSoldOutException("Tickets for type '%s' are sold out".formatted(ticketTypeId));
        }

        // Create ticket
        Ticket ticket = new Ticket();
        ticket.setStatus(TicketStatusEnum.PURCHASED);
        ticket.setTicketType(ticketType);
        ticket.setPurchaser(user);

        Ticket savedTicket = ticketRepository.save(ticket);

        // Generate QR code and associate with ticket
        qrCodeService.generateQrCode(savedTicket);

        log.info("User {} purchased ticket {} for ticket type {}", userId, savedTicket.getId(), ticketTypeId);

        return savedTicket;
    }
}
