package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingStatus;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository.DateRange;

class DeskBookingsRepositoryTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 20);
    private static final LocalDate YESTERDAY = TODAY.minusDays(1);

    private static DateRange range(final DeskBookingStatus status, final LocalDate from,
            final LocalDate to) {
        return DeskBookingsRepository.range(
                DeskBookingsRequestDTO.builder().status(status).from(from).to(to).build(), TODAY);
    }

    @Test
    void shouldSelectTodayAndLaterWithoutStatusAndRange() {
        assertThat(range(null, null, null)).isEqualTo(new DateRange(TODAY, null, false));
    }

    @Test
    void shouldKeepFromWithoutStatus() {
        final LocalDate from = TODAY.minusYears(1);

        assertThat(range(null, from, null)).isEqualTo(new DateRange(from, null, false));
    }

    @Test
    void shouldNotDefaultFromWhenOnlyToIsGiven() {
        final LocalDate to = TODAY.minusDays(5);

        assertThat(range(null, null, to)).isEqualTo(new DateRange(null, to, false));
    }

    @Test
    void shouldSelectRangeWithoutStatus() {
        final LocalDate from = TODAY.minusDays(10);
        final LocalDate to = TODAY.plusDays(10);

        assertThat(range(null, from, to)).isEqualTo(new DateRange(from, to, false));
    }

    @Test
    void shouldSelectUpcomingOldestFirst() {
        assertThat(range(DeskBookingStatus.UPCOMING, null, null))
                .isEqualTo(new DateRange(TODAY, null, false));
    }

    @Test
    void shouldNotSelectPastDaysAsUpcoming() {
        final LocalDate to = TODAY.plusDays(7);

        assertThat(range(DeskBookingStatus.UPCOMING, TODAY.minusDays(3), to))
                .isEqualTo(new DateRange(TODAY, to, false));
    }

    @Test
    void shouldKeepLaterFromForUpcoming() {
        final LocalDate from = TODAY.plusDays(3);

        assertThat(range(DeskBookingStatus.UPCOMING, from, null))
                .isEqualTo(new DateRange(from, null, false));
    }

    @Test
    void shouldSelectCompletedNewestFirst() {
        assertThat(range(DeskBookingStatus.COMPLETED, null, null))
                .isEqualTo(new DateRange(null, YESTERDAY, true));
    }

    @Test
    void shouldNotSelectTodayAsCompleted() {
        final LocalDate from = TODAY.minusMonths(1);

        assertThat(range(DeskBookingStatus.COMPLETED, from, TODAY.plusDays(3)))
                .isEqualTo(new DateRange(from, YESTERDAY, true));
    }

    @Test
    void shouldKeepEarlierToForCompleted() {
        final LocalDate to = TODAY.minusDays(10);

        assertThat(range(DeskBookingStatus.COMPLETED, null, to))
                .isEqualTo(new DateRange(null, to, true));
    }
}
