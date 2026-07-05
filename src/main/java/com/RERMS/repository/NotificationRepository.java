package com.RERMS.repository;

import com.RERMS.model.Notification;
import com.RERMS.model.NotificationStatus;
import com.RERMS.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUser(User user);
    List<Notification> findByUserAndStatus(User user, NotificationStatus status);
    long countByUserAndStatus(User user, NotificationStatus status);
}

