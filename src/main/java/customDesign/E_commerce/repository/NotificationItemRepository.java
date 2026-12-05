package customDesign.E_commerce.repository;

import customDesign.E_commerce.entity.NotificationItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationItemRepository extends JpaRepository<NotificationItem, Long> {
    Page<NotificationItem> findByRecipientEmail(String recipientEmail, Pageable pageable);
    Page<NotificationItem> findByRecipientEmailAndReadFlagFalse(String recipientEmail, Pageable pageable);
}

