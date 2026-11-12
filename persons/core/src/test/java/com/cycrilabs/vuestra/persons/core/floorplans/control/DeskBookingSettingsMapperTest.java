package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;

class DeskBookingSettingsMapperTest {
    private final DeskBookingSettingsMapper mapper = new DeskBookingSettingsMapperImpl();

    @Test
    void keepsSettingsLeftOutOfTheUpdate() {
        final DeskBookingSettings settings = new DeskBookingSettings();
        settings.setMaxUpcomingParkingBookings(3);
        settings.setSeriesHorizonDays(60);
        settings.setBookerNamesVisible(false);
        final UpdateDeskBookingSettingsDTO update = new UpdateDeskBookingSettingsDTO();
        update.setWindowDays(14);
        update.setMaxUpcomingBookings(5);
        update.setCancellationCutoffDays(1);
        update.setRoomMaxDurationMinutes(120);

        mapper.update(update, settings);

        assertThat(settings.getWindowDays()).isEqualTo(14);
        assertThat(settings.getMaxUpcomingBookings()).isEqualTo(5);
        assertThat(settings.getCancellationCutoffDays()).isEqualTo(1);
        assertThat(settings.getRoomMaxDurationMinutes()).isEqualTo(120);
        assertThat(settings.getMaxUpcomingParkingBookings()).isEqualTo(3);
        assertThat(settings.getSeriesHorizonDays()).isEqualTo(60);
        assertThat(settings.isBookerNamesVisible()).isFalse();
        assertThat(settings.isRecurringBookingsEnabled()).isTrue();
    }

    @Test
    void mapsTheSettingsOfTheGivenOrganization() {
        final UUID organizationId = UUID.randomUUID();
        final DeskBookingSettings settings = new DeskBookingSettings();
        settings.setWindowDays(7);
        settings.setPresenceReportEnabled(false);

        final DeskBookingSettingsDTO dto = mapper.toDTO(settings, organizationId);

        assertThat(dto.getOrganizationId()).isEqualTo(organizationId);
        assertThat(dto.getWindowDays()).isEqualTo(7);
        assertThat(dto.getRoomMaxDurationMinutes())
                .isEqualTo(DeskBookingSettings.DEFAULT_ROOM_MAX_DURATION_MINUTES);
        assertThat(dto.isPresenceReportEnabled()).isFalse();
    }
}
