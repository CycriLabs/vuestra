-- Privacy settings of desk booking
-- (com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings): whether employees
-- see who booked a desk, and whether admins and owners can open the presence report.
ALTER TABLE desk_booking_settings
    ADD COLUMN booker_names_visible    BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN presence_report_enabled BOOLEAN NOT NULL DEFAULT TRUE;
