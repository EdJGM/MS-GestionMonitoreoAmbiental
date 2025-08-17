package ec.edu.espe.ms_notificaciones.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_id", unique = true, nullable = false)
    private String notificationId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(nullable = false)
    private String recipient;

    @Column(nullable = false)
    private String status; // SENT, FAILED, PENDING

    @Column(nullable = false)
    private String priority; // CRITICAL, WARNING, INFO

    @Column(name = "notification_method", nullable = false)
    private String notificationMethod; // EMAIL, SMS, PUSH

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;
}