package com.projects.ecommerce.issue.dto;

import com.projects.ecommerce.issue.model.Issue;
import com.projects.ecommerce.issue.model.Issue.IssueStatus;
import com.projects.ecommerce.issue.model.Issue.IssueType;
import com.projects.ecommerce.issue.model.Issue.Severity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueDto {
    private Integer id;
    private String title;
    private String description;
    private IssueType type;
    private Severity severity;
    private IssueStatus status;
    private Integer userId;
    private String userEmail;
    private String screenshot;
    private String errorTrace;
    private String browserInfo;
    private String pageUrl;
    private Boolean isRead;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static IssueDto fromEntity(Issue issue) {
        return IssueDto.builder()
                .id(issue.getId())
                .title(issue.getTitle())
                .description(issue.getDescription())
                .type(issue.getType())
                .severity(issue.getSeverity())
                .status(issue.getStatus())
                .userId(issue.getUser() != null ? issue.getUser().getId() : null)
                .userEmail(issue.getUserEmail())
                .screenshot(issue.getScreenshot())
                .errorTrace(issue.getErrorTrace())
                .browserInfo(issue.getBrowserInfo())
                .pageUrl(issue.getPageUrl())
                .isRead(issue.getIsRead())
                .createdAt(issue.getCreatedAt())
                .updatedAt(issue.getUpdatedAt())
                .build();
    }
}
