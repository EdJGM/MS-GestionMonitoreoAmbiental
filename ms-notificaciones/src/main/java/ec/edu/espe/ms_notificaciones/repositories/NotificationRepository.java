package ec.edu.espe.ms_notificaciones.repositories;

import ec.edu.espe.ms_notificaciones.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByEventTypeOrderByTimestampDesc(String eventType);
    List<Notification> findByStatusOrderByTimestampDesc(String status);
    List<Notification> findByPriorityOrderByTimestampDesc(String priority);
    List<Notification> findByRecipientOrderByTimestampDesc(String recipient);
    List<Notification> findByTimestampAfter(LocalDateTime timestamp);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.status = :status")
    Long countByStatus(@Param("status") String status);

    @Query("SELECT n.priority, COUNT(n) FROM Notification n GROUP BY n.priority")
    List<Object[]> countByPriority();
}