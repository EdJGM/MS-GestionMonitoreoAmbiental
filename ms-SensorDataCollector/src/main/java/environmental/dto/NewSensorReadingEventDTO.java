package environmental.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewSensorReadingEventDTO {
    private String eventId;
    private String sensorId;
    private String type;
    private Double value;
    private String timestamp;
}