package ec.edu.espe.ms_notificaciones.services;

import ec.edu.espe.ms_notificaciones.dto.AlertDTO;
import ec.edu.espe.ms_notificaciones.entity.Notification;
import ec.edu.espe.ms_notificaciones.repositories.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository repository;

    @Autowired
    private LocalEventStore localEventStore;

    @Autowired
    private RestTemplate restTemplate;

    private final Queue<AlertDTO> lowPriorityQueue = new LinkedList<>();
    private final Queue<AlertDTO> warningQueue = new LinkedList<>();
    private boolean notificationsPaused = false;


    public void processAlert(AlertDTO alert) {
        String priority = determinePriority(alert.getType());
        alert.setPriority(priority);

        // Si las notificaciones están pausadas, solo procesar críticas
        if (notificationsPaused && !"CRITICAL".equals(priority)) {
            System.out.println("⏸️ Notificación pausada - Agregando a cola: " + alert.getType());

            switch (priority) {
                case "WARNING":
                    warningQueue.offer(alert);
                    break;
                case "INFO":
                    lowPriorityQueue.offer(alert);
                    break;
            }
            return;
        }

        switch (priority) {
            case "CRITICAL":
                sendImmediateNotification(alert);
                break;
            case "WARNING":
                warningQueue.offer(alert);
                break;
            case "INFO":
                lowPriorityQueue.offer(alert);
                break;
        }
    }

    private String determinePriority(String alertType) {
        switch (alertType) {
            case "SeismicActivityDetected":
                return "CRITICAL";
            case "HighTemperatureAlert":
                return "WARNING";
            case "LowHumidityWarning":
                return "WARNING";
            case "SensorInactiveAlert":
                return "INFO";
            default:
                return "INFO";
        }
    }

    public void sendImmediateNotification(AlertDTO alert) {
        try {
            // Enviar por múltiples canales para alertas críticas
            sendEmailNotification(alert);
            sendSMSNotification(alert);
            sendPushNotification(alert);

            saveNotificationRecord(alert, "SENT", "MULTIPLE");

        } catch (Exception e) {
            saveNotificationRecord(alert, "FAILED", "MULTIPLE");
            localEventStore.storeEvent(alert.toString());
        }
    }

    public void processLowPriorityNotifications() {
        // Procesar alertas de WARNING
        while (!warningQueue.isEmpty()) {
            AlertDTO alert = warningQueue.poll();
            try {
                sendEmailNotification(alert);
                saveNotificationRecord(alert, "SENT", "EMAIL");
            } catch (Exception e) {
                saveNotificationRecord(alert, "FAILED", "EMAIL");
            }
        }

        // Procesar alertas de INFO
        while (!lowPriorityQueue.isEmpty()) {
            AlertDTO alert = lowPriorityQueue.poll();
            try {
                sendEmailNotification(alert);
                saveNotificationRecord(alert, "SENT", "EMAIL");
            } catch (Exception e) {
                saveNotificationRecord(alert, "FAILED", "EMAIL");
            }
        }
    }

    private void sendEmailNotification(AlertDTO alert) {
        try {
            Map<String, Object> emailData = new HashMap<>();
            emailData.put("recipient", "admin@environmental-system.com");
            emailData.put("subject", "Alerta Ambiental: " + alert.getType());
            emailData.put("body", buildEmailBody(alert));

            restTemplate.postForObject("http://localhost:8081/mock-external/email", emailData, Map.class);
        } catch (Exception e) {
            System.out.println("Error enviando email: " + e.getMessage());
        }
    }

    private void sendSMSNotification(AlertDTO alert) {
        try {
            Map<String, Object> smsData = new HashMap<>();
            smsData.put("phone", "+593999999999");
            smsData.put("message", "ALERTA: " + alert.getType() + " - Sensor: " + alert.getSensorId());

            restTemplate.postForObject("http://localhost:8081/mock-external/sms", smsData, Map.class);
        } catch (Exception e) {
            System.out.println("Error enviando SMS: " + e.getMessage());
        }
    }

    private void sendPushNotification(AlertDTO alert) {
        try {
            Map<String, Object> pushData = new HashMap<>();
            pushData.put("deviceId", "device-001");
            pushData.put("title", "Alerta Ambiental");
            pushData.put("message", alert.getType() + " - Sensor: " + alert.getSensorId());

            restTemplate.postForObject("http://localhost:8081/mock-external/push", pushData, Map.class);
        } catch (Exception e) {
            System.out.println("Error enviando push: " + e.getMessage());
        }
    }

    private String buildEmailBody(AlertDTO alert) {
        return String.format(
                "Se ha detectado una alerta ambiental:\n\n" +
                        "Tipo: %s\n" +
                        "Sensor: %s\n" +
                        "Valor: %.2f\n" +
                        "Umbral: %.2f\n" +
                        "Fecha: %s\n" +
                        "Prioridad: %s\n\n" +
                        "Por favor, tome las acciones necesarias.",
                alert.getType(),
                alert.getSensorId(),
                alert.getValue(),
                alert.getThreshold(),
                alert.getTimestamp(),
                alert.getPriority()
        );
    }

    private void saveNotificationRecord(AlertDTO alert, String status, String method) {
        Notification notification = new Notification();
        notification.setNotificationId("NOT-" + System.currentTimeMillis());
        notification.setEventType(alert.getType());
        notification.setRecipient("admin@environmental-system.com");
        notification.setStatus(status);
        notification.setPriority(alert.getPriority());
        notification.setNotificationMethod(method);
        notification.setMessage(buildEmailBody(alert));
        notification.setTimestamp(LocalDateTime.now());

        if ("SENT".equals(status)) {
            notification.setSentAt(LocalDateTime.now());
        }

        repository.save(notification);
    }

    public List<Notification> getAllNotifications() {
        return repository.findAll();
    }

    public List<Notification> getNotificationsByPriority(String priority) {
        return repository.findByPriorityOrderByTimestampDesc(priority);
    }

    public Map<String, Object> getNotificationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", repository.count());
        stats.put("sent", repository.countByStatus("SENT"));
        stats.put("failed", repository.countByStatus("FAILED"));
        stats.put("pending", repository.countByStatus("PENDING"));

        List<Object[]> priorityStats = repository.countByPriority();
        Map<String, Long> priorityMap = new HashMap<>();
        for (Object[] row : priorityStats) {
            priorityMap.put((String) row[0], (Long) row[1]);
        }
        stats.put("byPriority", priorityMap);

        return stats;
    }

    public void pauseNotificacions() {
        this.notificationsPaused = true;
        System.out.println("🔴 Notificaciones pausadas debido a evento del sistema");
    }

    public void resumeNotificacions() {
        this.notificationsPaused = false;
        System.out.println("🟢 Notificaciones reanudadas - Sistema restaurado");

        // Procesar notificaciones pendientes cuando se reanude
        processLowPriorityNotifications();
    }

    public boolean areNotificationsPaused() {
        return notificationsPaused;
    }
}