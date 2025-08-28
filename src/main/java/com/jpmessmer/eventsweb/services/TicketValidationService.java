package com.jpmessmer.eventsweb.services;


import com.jpmessmer.eventsweb.model.TicketValidation;

import java.util.UUID;

public interface TicketValidationService {

    TicketValidation validateTicketByQrCode(UUID qrCodeId);
    TicketValidation validateTicketManually(UUID ticketId);
}
