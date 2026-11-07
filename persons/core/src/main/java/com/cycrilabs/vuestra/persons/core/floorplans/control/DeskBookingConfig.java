package com.cycrilabs.vuestra.persons.core.floorplans.control;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.persons.desk-booking")
public interface DeskBookingConfig {
    /**
     * How many days ahead of today desks can be booked in organizations that have not changed
     * their desk booking settings.
     */
    @WithDefault("14")
    int windowDays();

    /**
     * How many days ahead of today a desk booking series may reach in organizations that have
     * not changed their desk booking settings.
     */
    @WithDefault("90")
    int seriesHorizonDays();
}
