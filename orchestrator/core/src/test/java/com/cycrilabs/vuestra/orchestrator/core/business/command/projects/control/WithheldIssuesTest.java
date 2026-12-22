package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssueFailureDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;

class WithheldIssuesTest {
    private static final UUID A = UUID.randomUUID();
    private static final UUID B = UUID.randomUUID();
    private static final UUID C = UUID.randomUUID();

    @Test
    void issuesAreSplitByAccess() {
        final WithheldIssues issues = WithheldIssues.of(List.of(A, B, C, B), Set.of(A, C));

        assertThat(issues.allowed()).containsExactly(A, C);
        assertThat(issues.withheld()).containsExactly(B);
    }

    @Test
    void withheldIssuesAreReportedAsNotFound() {
        final ProcessResponseDTO<BulkIssuesResultDTO> processResponse = new ProcessResponseDTO<>();
        processResponse.setData(new BulkIssuesResultDTO());
        processResponse.getData().getSucceeded().add(A);

        final ProcessResponseDTO<BulkIssuesResultDTO> response =
                WithheldIssues.of(List.of(A, B), Set.of(A)).report(processResponse);

        assertThat(response.getData().getSucceeded()).containsExactly(A);
        assertThat(response.getData().getFailed()).extracting(BulkIssueFailureDTO::getIssueId,
                BulkIssueFailureDTO::getReason).containsExactly(
                Tuple.tuple(B, "Issue with ID \"" + B + "\" not found."));
    }

    @Test
    void withoutProcessOnlyTheWithheldIssuesAreReported() {
        final ProcessResponseDTO<BulkIssuesResultDTO> response =
                WithheldIssues.of(List.of(B), Set.of()).report(null);

        assertThat(response.getMetadata()).isNotNull();
        assertThat(response.getData().getSucceeded()).isEmpty();
        assertThat(response.getData().getFailed()).extracting(BulkIssueFailureDTO::getIssueId)
                .containsExactly(B);
    }
}
