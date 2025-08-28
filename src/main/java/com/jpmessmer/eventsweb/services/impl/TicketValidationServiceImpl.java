package com.jpmessmer.eventsweb.services.impl;

import com.jpmessmer.eventsweb.exceptions.QrCodeNotFoundException;
import com.jpmessmer.eventsweb.exceptions.TicketNotFoundException;
import com.jpmessmer.eventsweb.model.QrCode;
import com.jpmessmer.eventsweb.model.Ticket;
import com.jpmessmer.eventsweb.model.TicketValidation;
import com.jpmessmer.eventsweb.model.enums.QrCodeStatusEnum;
import com.jpmessmer.eventsweb.model.enums.TicketValidationMethod;
import com.jpmessmer.eventsweb.model.enums.TicketValidationStatusEnum;
import com.jpmessmer.eventsweb.repositories.QrCodeRepository;
import com.jpmessmer.eventsweb.repositories.TicketRepository;
import com.jpmessmer.eventsweb.repositories.TicketValidationRespository;
import com.jpmessmer.eventsweb.services.TicketValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TicketValidationServiceImpl implements TicketValidationService {

    private final QrCodeRepository qrCodeRepository;
    private final TicketValidationRespository ticketValidationRespository;
    private final TicketRepository ticketRepository;

    @Override
    public TicketValidation validateTicketByQrCode(UUID qrCodeId) {
        QrCode qrCode = qrCodeRepository.findByIdAndStatus(qrCodeId, QrCodeStatusEnum.ACTIVE)
                .orElseThrow(() -> new QrCodeNotFoundException(
                        "Active QR code not found for id " + qrCodeId));

        return validateTicket(qrCode.getTicket(), TicketValidationMethod.QR_SCAN);
    }

    @Override
    public TicketValidation validateTicketManually(UUID ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found for id " + ticketId));

        return validateTicket(ticket, TicketValidationMethod.MANUAL);
    }

    private TicketValidation validateTicket(Ticket ticket, TicketValidationMethod method) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null for validation");
        }

        TicketValidation validation = new TicketValidation();
        validation.setTicket(ticket);
        validation.setValidationMethod(method);

        boolean alreadyValidated = ticket.getValidations().stream()
                .anyMatch(v -> TicketValidationStatusEnum.VALID.equals(v.getStatus()));

        validation.setStatus(alreadyValidated
                ? TicketValidationStatusEnum.INVALID
                : TicketValidationStatusEnum.VALID);

        TicketValidation saved = ticketValidationRespository.save(validation);
        log.info("Validated ticket {} via {} → status: {}",
                ticket.getId(), method, saved.getStatus());

        return saved;
    }
}
