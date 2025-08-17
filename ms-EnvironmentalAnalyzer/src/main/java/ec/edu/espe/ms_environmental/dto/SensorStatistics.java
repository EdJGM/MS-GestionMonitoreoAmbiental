package ec.edu.espe.ms_environmental.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SensorStatistics {
    private String type;
    private Double average;
    private Double max;
    private Double min;
    private Integer count;
}