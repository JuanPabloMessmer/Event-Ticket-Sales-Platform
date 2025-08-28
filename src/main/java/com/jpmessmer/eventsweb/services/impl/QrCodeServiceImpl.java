package com.jpmessmer.eventsweb.services.impl;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.jpmessmer.eventsweb.exceptions.QrCodeGenerationException;
import com.jpmessmer.eventsweb.exceptions.QrCodeNotFoundException;
import com.jpmessmer.eventsweb.model.QrCode;
import com.jpmessmer.eventsweb.model.Ticket;
import com.jpmessmer.eventsweb.model.enums.QrCodeStatusEnum;
import com.jpmessmer.eventsweb.repositories.QrCodeRepository;
import com.jpmessmer.eventsweb.services.QrCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class QrCodeServiceImpl implements QrCodeService {

    private static final int QR_HEIGHT = 300;
    private static final int QR_WIDTH = 300;

    private final QRCodeWriter qrCodeWriter;
    private final QrCodeRepository qrCodeRepository;

    @Override
    public QrCode generateQrCode(Ticket ticket) {
        if (ticket == null || ticket.getId() == null) {
            throw new IllegalArgumentException("Ticket cannot be null when generating QR code");
        }

        try {
            UUID qrId = UUID.randomUUID();
            String qrCodeImage = generateQrCodeImage(qrId);

            QrCode qrCode = new QrCode();
            qrCode.setId(qrId);
            qrCode.setStatus(QrCodeStatusEnum.ACTIVE);
            qrCode.setValue(qrCodeImage);
            qrCode.setTicket(ticket);

            QrCode saved = qrCodeRepository.saveAndFlush(qrCode);
            log.info("Generated QR code {} for ticket {}", saved.getId(), ticket.getId());
            return saved;
        } catch (WriterException | IOException ex) {
            throw new QrCodeGenerationException("Failed to generate QR code for ticket " + ticket.getId(), ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getQrCodeImageForUserAndTicket(UUID userId, UUID ticketId) {
        QrCode qrCode = qrCodeRepository.findByTicketIdAndTicketPurchaserId(ticketId, userId)
                .orElseThrow(() -> new QrCodeNotFoundException(
                        String.format("No QR code found for ticket %s and user %s", ticketId, userId)));

        try {
            return Base64.getDecoder().decode(qrCode.getValue());
        } catch (IllegalArgumentException ex) {
            log.error("Invalid Base64 QR code value for ticket {}: {}", ticketId, ex.getMessage());
            throw new QrCodeNotFoundException("Stored QR code is invalid for ticket " + ticketId, ex);
        }
    }

    private String generateQrCodeImage(UUID qrId) throws IOException, WriterException {
        BitMatrix bitMatrix = qrCodeWriter.encode(
                qrId.toString(),
                BarcodeFormat.QR_CODE,
                QR_WIDTH,
                QR_HEIGHT
        );
        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(bufferedImage, "PNG", baos);
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        }
    }
}
