package com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.processes.control;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

import org.cibseven.bpm.engine.cdi.BusinessProcessEvent;

@ApplicationScoped
public class ProcessEventListener {
    public record ProcessStatus(String processInstanceId, String name) {
    }

    public void onProcessEvent(@Observes final BusinessProcessEvent businessProcessEvent) {
        //        final ProcessStatus status = getStatus(businessProcessEvent);

        //        processIdSessions.stream()
        //                .filter(session -> hasSubscribedTo(session, status))
        //                .forEach(session -> sendCurrentStatus(session, status));
        //        }
    }

}
