package ec.edu.espe.ms_notificaciones.config;

import ec.edu.espe.ms_notificaciones.services.RelojProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import ec.edu.espe.ms_notificaciones.services.NotificationService;

@Configuration
@EnableScheduling
public class SchedulerConfig {
    @Autowired
    private RelojProducer relojProducer;

    // Agregar inyección
    @Autowired
    private NotificationService notificationService;

    @Scheduled(fixedRate = 10000)
    public void reportarHora(){
        try {
            relojProducer.enviarHora();
            System.out.println("Nodo: ms-notificaciones -> Enviando hora");
        } catch (Exception e) {
            System.out.println("Error al reportar la hora: " + e.getMessage());
        }
    }

    @Scheduled(fixedRate = 1800000) // 30 minutos
    public void processLowPriorityNotifications() {
        try {
            notificationService.processLowPriorityNotifications();
            System.out.println("Procesamiento de notificaciones de baja prioridad completado");
        } catch (Exception e) {
            System.out.println("Error al procesar notificaciones de baja prioridad: " + e.getMessage());
        }
    }
}