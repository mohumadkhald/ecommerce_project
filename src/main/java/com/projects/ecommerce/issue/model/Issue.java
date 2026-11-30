package com.projects.ecommerce.issue.model;

import com.projects.ecommerce.user.model.User;
import com.projects.ecommerce.utilts.Base;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "issues")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Issue extends Base {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IssueType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IssueStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "user_email")
    private String userEmail;

    @Column(name = "screenshot_url")
    private String screenshot;

    @Column(name = "error_trace", length = 4000)
    private String errorTrace;

    @Column(name = "browser_info")
    private String browserInfo;

    @Column(name = "page_url")
    private String pageUrl;

    @Column(name = "is_read", nullable = false)
    private Boolean isRead;

    public enum IssueType {
        bug,
        feature,
        complaint,
        error,
        other
    }

    public enum Severity {
        low,
        medium,
        high,
        critical
    }

    public enum IssueStatus {
        open,
        in_progress,
        resolved,
        closed
    }
}
