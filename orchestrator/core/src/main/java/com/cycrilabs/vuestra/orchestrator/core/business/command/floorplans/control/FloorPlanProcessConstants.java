package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PropertyEntityType;

public final class FloorPlanProcessConstants {
    public static final String ORGANIZATION_ID = "organizationId";
    public static final String CLOSURE_ID = "closureId";
    public static final String PROPERTY_KEY = "propertyKey";
    /**
     * Name of the {@code DeskType} whose properties a process changes; desks if missing.
     */
    public static final String DESK_TYPE = "deskType";

    private FloorPlanProcessConstants() {
    }

    /**
     * The properties of the desk type of a process variable {@link #DESK_TYPE}.
     */
    public static PropertyEntityType propertyEntityType(final String deskType) {
        return (deskType == null ? DeskType.DESK : DeskType.valueOf(deskType))
                .propertyEntityType();
    }
}
