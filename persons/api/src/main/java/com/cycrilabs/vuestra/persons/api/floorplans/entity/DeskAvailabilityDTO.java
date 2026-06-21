package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeskAvailabilityDTO {
    private UUID deskId;
    private String deskNumber;
    private LocalDate date;
    private boolean available;
    private UUID bookedByUserId;
}
