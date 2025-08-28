package com.jpmessmer.eventsweb.controllers;


import com.jpmessmer.eventsweb.mappers.TicketValidationMapper;
import com.jpmessmer.eventsweb.model.TicketValidation;
import com.jpmessmer.eventsweb.model.dto.TicketValidationRequestDto;
import com.jpmessmer.eventsweb.model.dto.TicketValidationResponseDto;
import com.jpmessmer.eventsweb.model.enums.TicketValidationMethod;
import com.jpmessmer.eventsweb.services.TicketValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ticket-validation")
@RequiredArgsConstructor
public class TicketValidationController {

        private final TicketValidationService ticketValidationService;
        private final TicketValidationMapper ticketValidationMapper;

        @PostMapping
        public ResponseEntity<TicketValidationResponseDto> validateTicket(
                @RequestBody TicketValidationRequestDto ticketValidationRequestDto
                ){
            TicketValidationMethod method = ticketValidationRequestDto.getMethod();
            TicketValidation ticketValidation;
            if (TicketValidationMethod.MANUAL.equals(method)){
                ticketValidation = ticketValidationService.validateTicketManually(
                        ticketValidationRequestDto.getId()
                );
            }else{
                ticketValidation = ticketValidationService.validateTicketByQrCode(
                        ticketValidationRequestDto.getId()
                );
            }
            return  ResponseEntity.ok(ticketValidationMapper.toTicketValidationResponseDto(ticketValidation));
        }
}
