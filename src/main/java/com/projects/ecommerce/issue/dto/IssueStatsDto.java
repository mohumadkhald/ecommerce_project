package com.projects.ecommerce.issue.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueStatsDto {

    private Long total;
    private Long open;
    private Long inProgress;
    private Long resolved;
    private Long closed;
    private Map<String, Long> byType;
    private Map<String, Long> bySeverity;
}
