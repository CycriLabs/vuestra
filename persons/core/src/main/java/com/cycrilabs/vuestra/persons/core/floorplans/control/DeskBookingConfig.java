package com.cycrilabs.vuestra.persons.core.floorplans.control;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.persons.desk-booking")
public interface DeskBookingConfig {
    /**
     * How many days ahead of today desks can be booked.
     */
    @WithDefault("14")
    int windowDays();
}
