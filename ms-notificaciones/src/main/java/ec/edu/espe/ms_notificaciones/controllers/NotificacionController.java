package ec.edu.espe.ms_notificaciones.controllers;

import ec.edu.espe.ms_notificaciones.services.NotificationService;
import ec.edu.espe.ms_notificaciones.dto.ResponseDTO;
import ec.edu.espe.ms_notificaciones.entity.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {

    //inyeccion de dependencias
    @Autowired
    private NotificationService notificacionService;

    @GetMapping
    public ResponseEntity<ResponseDTO> getAllNotifications() {
        try {
            List<Notification> notifications = notificacionService.getAllNotifications();
            return ResponseEntity.ok(new ResponseDTO("Lista de notificaciones", notifications));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ResponseDTO("Error: " + e.getMessage(), null));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<ResponseDTO> getNotificationStats() {
        try {
            var stats = notificacionService.getNotificationStatistics();
            return ResponseEntity.ok(new ResponseDTO("Estadísticas de notificaciones", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ResponseDTO("Error: " + e.getMessage(), null));
        }
    }

    @GetMapping("/priority/{priority}")
    public ResponseEntity<ResponseDTO> getNotificationsByPriority(@PathVariable String priority) {
        try {
            List<Notification> notifications = notificacionService.getNotificationsByPriority(priority);
            return ResponseEntity.ok(new ResponseDTO("Notificaciones de prioridad " + priority, notifications));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ResponseDTO("Error: " + e.getMessage(), null));
        }
    }
}
