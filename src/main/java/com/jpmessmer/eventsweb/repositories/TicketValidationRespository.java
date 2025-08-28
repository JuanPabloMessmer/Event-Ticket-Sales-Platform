package com.jpmessmer.eventsweb.repositories;


import com.jpmessmer.eventsweb.model.TicketValidation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TicketValidationRespository extends JpaRepository<TicketValidation, UUID> {

}
