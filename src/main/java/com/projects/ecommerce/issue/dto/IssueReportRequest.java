package com.projects.ecommerce.issue.dto;

import com.projects.ecommerce.issue.model.Issue.IssueStatus;
import com.projects.ecommerce.issue.model.Issue.IssueType;
import com.projects.ecommerce.issue.model.Issue.Severity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueReportRequest {
    private String title;
    private String description;
    private IssueType type;
    private Severity severity;
    private String userEmail;
    private String errorTrace;
    private String browserInfo;
    private String pageUrl;
}
