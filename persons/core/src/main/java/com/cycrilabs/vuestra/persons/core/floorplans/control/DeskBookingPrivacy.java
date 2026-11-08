package com.cycrilabs.vuestra.persons.core.floorplans.control;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;

/**
 * Who sees the persons of desk bookings: organizations can hide them from employees, while admins
 * and owners always see them and everyone sees their own bookings.
 */
public final class DeskBookingPrivacy {
    private DeskBookingPrivacy() {
    }

    /**
     * Whether the viewer sees the persons of the bookings of others in the organization.
     */
    public static boolean showsBookerNames(final DeskBookingSettings settings,
            final boolean admin) {
        return admin || settings.isBookerNamesVisible();
    }

    /**
     * Whether the viewer sees the person of a booking.
     *
     * @param namesVisible
     *         see {@link #showsBookerNames}
     * @param mine
     *         whether the booking is the viewer's own
     */
    public static boolean showsBooker(final boolean namesVisible, final boolean mine) {
        return namesVisible || mine;
    }
}
