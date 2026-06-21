package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BulkDeleteIssuesDTO {
    @NotNull(message = "Issue IDs list cannot be null")
    @NotEmpty(message = "Issue IDs list cannot be empty")
    @Size(max = 1000, message = "Cannot delete more than 1000 issues at once")
    private List<UUID> issueIds;
}
