package com.jpmessmer.eventsweb.services;


import com.jpmessmer.eventsweb.model.QrCode;
import com.jpmessmer.eventsweb.model.Ticket;

import java.util.UUID;

public interface QrCodeService {

    QrCode generateQrCode(Ticket ticket);

    byte[] getQrCodeImageForUserAndTicket(UUID userId, UUID ticket);

}

