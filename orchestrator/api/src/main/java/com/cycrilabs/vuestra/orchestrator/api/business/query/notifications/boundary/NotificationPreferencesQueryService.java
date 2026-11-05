package com.cycrilabs.vuestra.orchestrator.api.business.query.notifications.boundary;

import com.cycrilabs.vuestra.notifications.api.preferences.entity.NotificationPreferenceDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

public interface NotificationPreferencesQueryService {
    /**
     * The notification preferences of the current person; empty if no person is connected to the
     * login.
     */
    ListDTO<NotificationPreferenceDTO> readMine();
}
