package ec.edu.espe.ms_notificaciones.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SystemEventDTO {
    private String eventId;
    private String type; // SystemOfflineEvent, SystemBackOnlineEvent
    private String timestamp;
}