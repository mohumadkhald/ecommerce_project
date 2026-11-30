package com.projects.ecommerce.issue.controller;

import com.projects.ecommerce.issue.dto.IssueDto;
import com.projects.ecommerce.issue.dto.IssueReportRequest;
import com.projects.ecommerce.issue.dto.IssueStatsDto;
import com.projects.ecommerce.issue.dto.IssueStatusUpdateRequest;
import com.projects.ecommerce.issue.model.Issue;
import com.projects.ecommerce.issue.service.IssueService;
import com.projects.ecommerce.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/issues")
@AllArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:4200", "https://angular-ecommerc.vercel.app"})
@Tag(name = "Issues", description = "Issue reporting and management APIs")
public class IssueController {

    private final IssueService issueService;
    private final UserService userService;

    /**
     * Helper: extract userId from JWT token with null check
     */
    private Integer getUserIdFromToken(String jwtToken) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        if (userId == null) {
            log.warn("Unable to resolve userId from JWT token");
            throw new SecurityException("User not authenticated");
        }
        return userId;
    }

    /**
     * GET /api/issues - Get all issues with pagination (for dashboard)
     */
    @GetMapping
    @Operation(summary = "Get all issues", description = "Retrieve paginated list of all issues")
    public ResponseEntity<Page<IssueDto>> getAllIssues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize) {

        Page<IssueDto> issues = issueService.getAllIssues(page, pageSize);
        return ResponseEntity.ok(issues);
    }

    /**
     * GET /api/issues/stats - Get issue statistics
     */
    @GetMapping("/stats")
    @Operation(summary = "Get issue stats", description = "Retrieve issue statistics grouped by status, type, and severity")
    public ResponseEntity<IssueStatsDto> getIssueStats() {
        IssueStatsDto stats = issueService.getStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * POST /api/issues - Report a new issue (with optional screenshot)
     */
    @PostMapping
    @Operation(summary = "Report issue", description = "Create a new issue report from the user")
    public ResponseEntity<IssueDto> reportIssue(
            @RequestHeader("Authorization") String jwtToken,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam(value = "type", defaultValue = "other") String type,
            @RequestParam(value = "severity", defaultValue = "medium") String severity,
            @RequestParam(value = "userEmail", required = false) String userEmail,
            @RequestParam(value = "screenshot", required = false) MultipartFile screenshot) {

        Integer userId = getUserIdFromToken(jwtToken);

        Issue.IssueType issueType;
        Issue.Severity severityEnum;

        try {
            issueType = Issue.IssueType.valueOf(type);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid issue type: {}, defaulting to 'other'", type);
            issueType = Issue.IssueType.other;
        }

        try {
            severityEnum = Issue.Severity.valueOf(severity);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid severity: {}, defaulting to 'medium'", severity);
            severityEnum = Issue.Severity.medium;
        }

        IssueReportRequest request = IssueReportRequest.builder()
                .title(title)
                .description(description)
                .type(issueType)
                .severity(severityEnum)
                .userEmail(userEmail)
                .build();

        IssueDto issue = issueService.createIssue(userId, request, screenshot);
        return ResponseEntity.status(HttpStatus.CREATED).body(issue);
    }

    /**
     * POST /api/issues/auto-error - Auto-report an error
     */
    @PostMapping("/auto-error")
    @Operation(summary = "Auto report error", description = "Automatically report an error from the frontend")
    public ResponseEntity<IssueDto> reportAutoError(
            @RequestHeader("Authorization") String jwtToken,
            @RequestBody IssueReportRequest request) {

        Integer userId = getUserIdFromToken(jwtToken);
        IssueDto issue = issueService.createAutoError(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(issue);
    }

    /**
     * GET /api/issues/my-issues - Get user's issues with pagination
     */
    @GetMapping("/my-issues")
    @Operation(summary = "Get my issues", description = "Retrieve paginated list of issues for the authenticated user")
    public ResponseEntity<Page<IssueDto>> getMyIssues(
            @RequestHeader("Authorization") String jwtToken,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize) {

        Integer userId = getUserIdFromToken(jwtToken);
        Page<IssueDto> issues = issueService.getMyIssues(userId, page, pageSize);
        return ResponseEntity.ok(issues);
    }

    /**
     * GET /api/issues/my-issues/open/count - Count open issues for user
     */
    @GetMapping("/my-issues/open/count")
    @Operation(summary = "Count open issues", description = "Get the count of open issues for the authenticated user")
    public ResponseEntity<Long> getOpenIssuesCount(
            @RequestHeader("Authorization") String jwtToken) {

        Integer userId = getUserIdFromToken(jwtToken);
        Long count = issueService.countOpenIssues(userId);
        return ResponseEntity.ok(count);
    }

    /**
     * GET /api/issues/{id} - Get issue by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get issue", description = "Retrieve a specific issue by its ID")
    public ResponseEntity<IssueDto> getIssueById(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer id) {

        getUserIdFromToken(jwtToken);
        IssueDto issue = issueService.getIssueById(id);
        return ResponseEntity.ok(issue);
    }

    /**
     * PATCH /api/issues/{id}/status - Update issue status
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update issue status", description = "Update the status of an issue")
    public ResponseEntity<IssueDto> updateIssueStatus(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer id,
            @RequestBody IssueStatusUpdateRequest request) {

        getUserIdFromToken(jwtToken);
        IssueDto issue = issueService.updateIssueStatus(id, request.getStatus());
        return ResponseEntity.ok(issue);
    }

    /**
     * DELETE /api/issues/{id} - Delete an issue
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete issue", description = "Delete an issue by its ID")
    public ResponseEntity<Void> deleteIssue(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer id) {

        getUserIdFromToken(jwtToken);
        issueService.deleteIssue(id);
        return ResponseEntity.noContent().build();
    }
}
