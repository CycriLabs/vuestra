package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class DeskBookingDTO extends BaseDTO {
    private UUID id;
    private UUID deskId;
    private UUID userId;
    private LocalDate bookingDate;
}
