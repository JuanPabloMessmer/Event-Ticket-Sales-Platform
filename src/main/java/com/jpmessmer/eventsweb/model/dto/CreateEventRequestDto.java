package com.jpmessmer.eventsweb.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jpmessmer.eventsweb.model.enums.EventStatusEnum;
import com.jpmessmer.eventsweb.model.requests.CreateTicketTypeRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateEventRequestDto {

        @NotBlank(message = "Event name is required")
        private String name;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime startTime;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime endTime;

        @NotBlank(message = "Venue information is required")
        private String venue;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime salesStart;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime salesEnd;

        @NotNull(message = "Event status must be provided")
        private EventStatusEnum status;

        @NotEmpty(message = "At least one ticket type is required")
        @Valid
        private List<CreateTicketTypeRequestDto> ticketTypes;


}
