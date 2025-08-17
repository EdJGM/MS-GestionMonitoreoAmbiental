package ec.edu.espe.ms_notificaciones.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.espe.ms_notificaciones.dto.AlertDTO;
import ec.edu.espe.ms_notificaciones.dto.NotificacionDTO;
import ec.edu.espe.ms_notificaciones.dto.SystemEventDTO;
import ec.edu.espe.ms_notificaciones.services.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AlertListener {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ObjectMapper mapper;

    @RabbitListener(queues = "alerts_cola")
    public void processAlert(String mensajeJson) {
        try {
            AlertDTO alert = mapper.readValue(mensajeJson, AlertDTO.class);
            notificationService.processAlert(alert);

            System.out.println("Alerta procesada: " + alert.getType() + " - Sensor: " + alert.getSensorId());
        } catch (Exception e) {
            System.err.println("Error procesando alerta: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @RabbitListener(queues = "system.events.cola")
    public void processSystemEvent(String mensajeJson) {
        try {
            SystemEventDTO systemEvent = mapper.readValue(mensajeJson, SystemEventDTO.class);

            if ("SystemOfflineEvent".equals(systemEvent.getType())) {
                System.out.println("⚠️ Sistema fuera de línea detectado - Pausando notificaciones");
                notificationService.pauseNotificacions();
            } else if ("SystemBackOnlineEvent".equals(systemEvent.getType())) {
                System.out.println("✅ Sistema restaurado - Reanudando notificaciones");
                notificationService.resumeNotificacions();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}