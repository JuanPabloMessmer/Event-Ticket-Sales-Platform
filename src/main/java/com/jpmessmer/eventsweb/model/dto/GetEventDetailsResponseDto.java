package com.jpmessmer.eventsweb.model.dto;


import com.jpmessmer.eventsweb.model.enums.EventStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetEventDetailsResponseDto {

    private String name;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String venue;

    private LocalDateTime salesStart;

    private LocalDateTime salesEnd;

    private EventStatusEnum status;

    private List<GetEventDetailsTicketTypesResponseDto> ticketTypes = new ArrayList<>();

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
