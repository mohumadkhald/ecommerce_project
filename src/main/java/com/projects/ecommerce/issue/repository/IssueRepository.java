package com.projects.ecommerce.issue.repository;

import com.projects.ecommerce.issue.model.Issue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Integer> {

    @Query("SELECT i FROM Issue i WHERE i.user.id = :userId")
    Page<Issue> findByUserId(@Param("userId") Integer userId, Pageable pageable);

    @Query("SELECT COUNT(i) FROM Issue i WHERE i.user.id = :userId AND i.status = 'open'")
    Long countOpenByUserId(@Param("userId") Integer userId);

    // Stats queries
    Long countByStatus(String status);

    @Query("SELECT i.type FROM Issue i")
    List<Issue.IssueType> findAllTypes();

    @Query("SELECT i.severity FROM Issue i")
    List<Issue.Severity> findAllSeverities();

    Long countByType(Issue.IssueType type);

    Long countBySeverity(Issue.Severity severity);
}
