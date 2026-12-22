package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import java.text.MessageFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssueFailureDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;

/**
 * The issues of a bulk change split into the ones the current user may change and the ones that
 * are withheld from the process. Withheld issues are reported as not found, like issues that do
 * not exist, so that the existence of issues in inaccessible projects is not revealed.
 *
 * @param allowed
 *         the issues the process changes, in the order of the request
 * @param withheld
 *         the other issues, without duplicates
 */
public record WithheldIssues(List<UUID> allowed, List<UUID> withheld) {
    /**
     * Split the issues of a request.
     *
     * @param issueIds
     *         the issues of the request
     * @param accessible
     *         the issues the current user may change
     */
    public static WithheldIssues of(final List<UUID> issueIds, final Set<UUID> accessible) {
        return new WithheldIssues(issueIds.stream().filter(accessible::contains).toList(),
                issueIds.stream().filter(id -> !accessible.contains(id)).distinct().toList());
    }

    /**
     * Report the withheld issues as failed in the response of the process, or in a response of
     * their own if no issue is left for a process.
     *
     * @param processResponse
     *         the response of the process; {@code null} if none ran
     */
    public ProcessResponseDTO<BulkIssuesResultDTO> report(
            final ProcessResponseDTO<BulkIssuesResultDTO> processResponse) {
        final ProcessResponseDTO<BulkIssuesResultDTO> response =
                processResponse != null ? processResponse : emptyResponse();
        if (response.getData() != null) {
            withheld.forEach(id -> response.getData().getFailed().add(new BulkIssueFailureDTO(
                    id, null, MessageFormat.format("Issue with ID \"{0}\" not found.", id))));
        }
        return response;
    }

    private static ProcessResponseDTO<BulkIssuesResultDTO> emptyResponse() {
        final ProcessResponseDTO<BulkIssuesResultDTO> response = new ProcessResponseDTO<>();
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.setData(new BulkIssuesResultDTO());
        return response;
    }
}
