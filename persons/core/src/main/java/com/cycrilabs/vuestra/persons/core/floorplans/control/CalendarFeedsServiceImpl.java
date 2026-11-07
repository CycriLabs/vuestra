package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.time.LocalDateTime;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.CalendarFeedsService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.CalendarFeedsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.CalendarFeed;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.persons.core.persons.boundary.PersonsRepository;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
@Transactional
public class CalendarFeedsServiceImpl implements CalendarFeedsService {
    private final CalendarFeedsRepository calendarFeedsRepository;
    private final PersonsRepository personsRepository;
    private final OrganizationAccess organizationAccess;

    @Override
    public CalendarFeedDTO readCalendarFeed() {
        return organizationAccess.currentPersonId()
                .flatMap(calendarFeedsRepository::findByPersonId)
                .map(feed -> new CalendarFeedDTO(true, createdOf(feed), null))
                .orElseGet(() -> new CalendarFeedDTO(false, null, null));
    }

    @Override
    public CalendarFeedDTO regenerateCalendarFeed() {
        final CalendarFeed feed = calendarFeedsRepository.findByPersonId(
                        organizationAccess.requireCurrentPersonId())
                .orElseGet(CalendarFeed::new);
        if (feed.getPerson() == null) {
            try {
                feed.setPerson(personsRepository.readById(
                        organizationAccess.requireCurrentPersonId()));
            } catch (final DataNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }
        final String token = CalendarFeedTokens.generate();
        feed.setTokenHash(CalendarFeedTokens.hash(token));
        calendarFeedsRepository.save(feed);
        return new CalendarFeedDTO(true, LocalDateTime.now(), token);
    }

    @Override
    public void revokeCalendarFeed() {
        calendarFeedsRepository.findByPersonId(organizationAccess.requireCurrentPersonId())
                .ifPresent(calendarFeedsRepository::delete);
    }

    /**
     * When the current token was created: regenerating replaces the token of the stored feed.
     */
    private static LocalDateTime createdOf(final CalendarFeed feed) {
        return feed.getUpdated() == null ? feed.getCreated() : feed.getUpdated();
    }
}
