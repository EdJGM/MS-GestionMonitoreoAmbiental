package ec.edu.espe.ms_environmental.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SensorReadingDTO {
    private String sensorId;
    private String type;
    private Double value;
    private String timestamp;
}