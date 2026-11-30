package com.projects.ecommerce.issue.service;

import com.projects.ecommerce.file.FileStorageService;
import com.projects.ecommerce.issue.dto.IssueDto;
import com.projects.ecommerce.issue.dto.IssueReportRequest;
import com.projects.ecommerce.issue.dto.IssueStatsDto;
import com.projects.ecommerce.issue.model.Issue;
import com.projects.ecommerce.issue.model.Issue.IssueStatus;
import com.projects.ecommerce.issue.repository.IssueRepository;
import com.projects.ecommerce.user.model.User;
import com.projects.ecommerce.user.repository.UserRepo;
import com.projects.ecommerce.user.expetion.UserNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class IssueService {

    private final IssueRepository issueRepository;
    private final UserRepo userRepo;
    private final FileStorageService fileStorageService;

    /**
     * Create a new issue report from user
     */
    public IssueDto createIssue(Integer userId, IssueReportRequest request, MultipartFile screenshot) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        Issue.IssueType issueType = request.getType() != null 
                ? request.getType() 
                : Issue.IssueType.other;
        
        Issue.Severity severity = request.getSeverity() != null 
                ? request.getSeverity() 
                : Issue.Severity.medium;

        String screenshotUrl = null;
        if (screenshot != null && !screenshot.isEmpty()) {
            try {
                screenshotUrl = fileStorageService.storeFile(screenshot, "issues");
            } catch (Exception e) {
                log.error("Failed to upload screenshot for issue", e);
            }
        }

        Issue issue = Issue.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(issueType)
                .severity(severity)
                .status(IssueStatus.open)
                .user(user)
                .userEmail(request.getUserEmail() != null ? request.getUserEmail() : user.getEmail())
                .screenshot(screenshotUrl)
                .errorTrace(request.getErrorTrace())
                .browserInfo(request.getBrowserInfo())
                .pageUrl(request.getPageUrl())
                .isRead(false)
                .build();

        Issue saved = issueRepository.save(issue);
        return IssueDto.fromEntity(saved);
    }

    /**
     * Create auto-reported error issue
     */
    public IssueDto createAutoError(Integer userId, IssueReportRequest request) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        Issue issue = Issue.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(Issue.IssueType.error)
                .severity(Issue.Severity.high)
                .status(IssueStatus.open)
                .user(user)
                .userEmail(user.getEmail())
                .errorTrace(request.getErrorTrace())
                .browserInfo(request.getBrowserInfo())
                .pageUrl(request.getPageUrl())
                .isRead(false)
                .build();

        Issue saved = issueRepository.save(issue);
        return IssueDto.fromEntity(saved);
    }

    /**
     * Get paginated issues for a specific user
     */
    public Page<IssueDto> getMyIssues(Integer userId, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return issueRepository.findByUserId(userId, pageable).map(IssueDto::fromEntity);
    }

    /**
     * Get issue by ID
     */
    public IssueDto getIssueById(Integer id) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Issue not found with id: " + id));
        return IssueDto.fromEntity(issue);
    }

    /**
     * Update issue status
     */
    public IssueDto updateIssueStatus(Integer id, String status) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Issue not found with id: " + id));

        try {
            IssueStatus newStatus = IssueStatus.valueOf(status);
            issue.setStatus(newStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status + ". Valid values: " + 
                    java.util.Arrays.toString(IssueStatus.values()));
        }

        Issue saved = issueRepository.save(issue);
        return IssueDto.fromEntity(saved);
    }

    /**
     * Delete an issue
     */
    public void deleteIssue(Integer id) {
        if (!issueRepository.existsById(id)) {
            throw new EntityNotFoundException("Issue not found with id: " + id);
        }
        issueRepository.deleteById(id);
    }

    /**
     * Count open issues for a user
     */
    public Long countOpenIssues(Integer userId) {
        return issueRepository.countOpenByUserId(userId);
    }

    /**
     * Get all issues with pagination (for admin/dashboard)
     */
    @Transactional
    public Page<IssueDto> getAllIssues(int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return issueRepository.findAll(pageable).map(IssueDto::fromEntity);
    }

    /**
     * Get issue statistics
     */
    public IssueStatsDto getStats() {
        Long total = issueRepository.count();
        Long open = issueRepository.countByStatus("open");
        Long inProgress = issueRepository.countByStatus("in_progress");
        Long resolved = issueRepository.countByStatus("resolved");
        Long closed = issueRepository.countByStatus("closed");

        // Count by type
        Map<String, Long> byType = new HashMap<>();
        for (Issue.IssueType type : Issue.IssueType.values()) {
            Long count = issueRepository.countByType(type);
            if (count > 0) {
                byType.put(type.name(), count);
            }
        }

        // Count by severity
        Map<String, Long> bySeverity = new HashMap<>();
        for (Issue.Severity severity : Issue.Severity.values()) {
            Long count = issueRepository.countBySeverity(severity);
            if (count > 0) {
                bySeverity.put(severity.name(), count);
            }
        }

        return IssueStatsDto.builder()
                .total(total)
                .open(open)
                .inProgress(inProgress)
                .resolved(resolved)
                .closed(closed)
                .byType(byType)
                .bySeverity(bySeverity)
                .build();
    }
}
