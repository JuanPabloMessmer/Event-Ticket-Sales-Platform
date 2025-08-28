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
public class GetPublishedEventDetailsResponseDto {

    private String name;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String venue;

    private List<GetPublishedEventDetailsTicketTypesResponseDto> ticketTypes = new ArrayList<>();

}
