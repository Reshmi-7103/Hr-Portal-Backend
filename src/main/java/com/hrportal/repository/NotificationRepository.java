
package com.hrportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.Notification;

/**
 * Repository for managing notification records.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientEmailAndRecipientRoleOrderByCreatedAtDesc(String recipientEmail, String recipientRole);
    List<Notification> findByRecipientEmailAndRecipientRoleAndIsReadFalseOrderByCreatedAtDesc(String recipientEmail, String recipientRole);
    long countByRecipientEmailAndRecipientRoleAndIsReadFalse(String recipientEmail, String recipientRole);
    // Fetch all notifications for a specific recipient.
    List<Notification> findByRecipientEmailOrderByCreatedAtDesc(String recipientEmail);

    // Fetch unread notifications for a specific recipient.
    List<Notification> findByRecipientEmailAndIsReadFalseOrderByCreatedAtDesc(String recipientEmail);

    // Count unread notifications for a specific recipient.
    long countByRecipientEmailAndIsReadFalse(String recipientEmail);
}


