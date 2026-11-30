package com.projects.ecommerce.notification.repository;

import com.projects.ecommerce.notification.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    
    Page<Notification> findByUserId(Integer userId, Pageable pageable);
    
    long countByUserIdAndIsReadFalse(Integer userId);
    
    void deleteByUserId(Integer userId);
}
