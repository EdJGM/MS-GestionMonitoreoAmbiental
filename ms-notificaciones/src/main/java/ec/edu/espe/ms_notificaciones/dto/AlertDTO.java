package ec.edu.espe.ms_notificaciones.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlertDTO {
    private String alertId;
    private String type;
    private String sensorId;
    private Double value;
    private Double threshold;
    private String timestamp;
    private String priority; // CRITICAL, WARNING, INFO
    private String message;
}