package com.vrls.repository;

import com.vrls.entity.Notification;
import com.vrls.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserOrderByCreatedAtDesc(
            User user,
            Pageable pageable
    );

    Page<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(
            User user,
            Pageable pageable
    );

    Long countByUserAndIsReadFalse(User user);

    Optional<Notification> findByIdAndUser(
            Long id,
            User user
    );

    List<Notification> findByUserAndIsReadFalse(User user);

    List<Notification> findByUser(User user);

    List<Notification> findByUserOrderByCreatedAtDesc(User user);

    boolean existsByIdAndUser(Long id, User user);

    void deleteByUser(User user);
}