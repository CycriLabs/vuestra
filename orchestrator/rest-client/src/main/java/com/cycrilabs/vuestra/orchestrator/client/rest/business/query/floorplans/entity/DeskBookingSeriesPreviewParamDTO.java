package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.entity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingFrequency;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;

/**
 * A desk booking series to preview, as query parameters; see {@link CreateDeskBookingSeriesDTO}.
 */
@Getter
@Setter
public class DeskBookingSeriesPreviewParamDTO {
    @NotNull
    @QueryParam("deskId")
    private UUID deskId;
    @NotNull
    @QueryParam("slot")
    private DeskBookingSlot slot;
    @NotNull
    @QueryParam("startDate")
    private LocalDate startDate;
    @NotNull
    @QueryParam("endDate")
    private LocalDate endDate;
    @NotNull
    @QueryParam("frequency")
    private DeskBookingFrequency frequency;
    @Min(1)
    @Max(CreateDeskBookingSeriesDTO.MAX_INTERVAL)
    @QueryParam("interval")
    @DefaultValue("1")
    private int interval;
    /**
     * The weekdays of a weekly series, as repeated parameter.
     */
    @QueryParam("weekdays")
    private List<DayOfWeek> weekdays;
    @QueryParam("personId")
    private UUID personId;

    public CreateDeskBookingSeriesDTO toSeries() {
        final CreateDeskBookingSeriesDTO series = new CreateDeskBookingSeriesDTO();
        series.setDeskId(deskId);
        series.setSlot(slot);
        series.setStartDate(startDate);
        series.setEndDate(endDate);
        series.setFrequency(frequency);
        series.setInterval(interval);
        series.setWeekdays(weekdays == null || weekdays.isEmpty()
                ? EnumSet.noneOf(DayOfWeek.class) : EnumSet.copyOf(weekdays));
        series.setPersonId(personId);
        return series;
    }
}
