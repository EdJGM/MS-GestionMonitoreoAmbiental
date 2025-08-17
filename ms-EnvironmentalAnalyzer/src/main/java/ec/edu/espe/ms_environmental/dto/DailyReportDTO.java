package ec.edu.espe.ms_environmental.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DailyReportDTO {
    private String date;
    private List<SensorStatistics> statistics = new ArrayList<>();

    public void addStatistics(SensorStatistics stats) {
        this.statistics.add(stats);
    }
}