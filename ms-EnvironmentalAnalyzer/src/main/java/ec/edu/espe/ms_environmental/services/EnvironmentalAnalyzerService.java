package ec.edu.espe.ms_environmental.services;

import ec.edu.espe.ms_environmental.dto.*;
import ec.edu.espe.ms_environmental.entities.Alert;
import ec.edu.espe.ms_environmental.entities.SensorReading;
import ec.edu.espe.ms_environmental.repositories.AlertRepository;
import ec.edu.espe.ms_environmental.repositories.SensorReadingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class EnvironmentalAnalyzerService {

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private SensorReadingRepository sensorReadingRepository;

    @Autowired
    private AlertProducer alertProducer;

    @Autowired
    private NotificacionProducer notificacionProducer;

    public void processNewSensorReading(SensorReadingDTO sensorData) {
        // Análisis de umbrales según especificaciones del PDF
        checkTemperatureAlert(sensorData);
        checkHumidityAlert(sensorData);
        checkSeismicActivity(sensorData);
    }

    private void checkTemperatureAlert(SensorReadingDTO data) {
        if ("temperature".equals(data.getType()) && data.getValue() > 40.0) {
            Alert alert = createAlert("HighTemperatureAlert", data.getSensorId(), data.getValue(), 40.0);
            alertRepository.save(alert);

            AlertDTO alertDTO = new AlertDTO(
                    alert.getAlertId(),
                    alert.getType(),
                    alert.getSensorId(),
                    alert.getValue(),
                    alert.getThreshold(),
                    alert.getTimestamp().toString()
            );

            alertProducer.sendAlert(alertDTO);
        }
    }

    private void checkHumidityAlert(SensorReadingDTO data) {
        if ("humidity".equals(data.getType()) && data.getValue() < 20.0) {
            Alert alert = createAlert("LowHumidityWarning", data.getSensorId(), data.getValue(), 20.0);
            alertRepository.save(alert);

            AlertDTO alertDTO = new AlertDTO(
                    alert.getAlertId(),
                    alert.getType(),
                    alert.getSensorId(),
                    alert.getValue(),
                    alert.getThreshold(),
                    alert.getTimestamp().toString()
            );

            alertProducer.sendAlert(alertDTO);
        }
    }

    private void checkSeismicActivity(SensorReadingDTO data) {
        if ("seismic".equals(data.getType()) && data.getValue() > 3.0) {
            Alert alert = createAlert("SeismicActivityDetected", data.getSensorId(), data.getValue(), 3.0);
            alertRepository.save(alert);

            AlertDTO alertDTO = new AlertDTO(
                    alert.getAlertId(),
                    alert.getType(),
                    alert.getSensorId(),
                    alert.getValue(),
                    alert.getThreshold(),
                    alert.getTimestamp().toString()
            );

            alertProducer.sendAlert(alertDTO);
        }
    }

    private Alert createAlert(String type, String sensorId, Double value, Double threshold) {
        Alert alert = new Alert();
        alert.setAlertId("ALT-" + System.currentTimeMillis());
        alert.setType(type);
        alert.setSensorId(sensorId);
        alert.setValue(value);
        alert.setThreshold(threshold);
        alert.setTimestamp(LocalDateTime.now());
        return alert;
    }

    // Tarea programada: Generación de reportes diarios cada 24 horas
    public void generateDailyReport() {
        try {
            LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
            List<SensorReading> readings = sensorReadingRepository.findByTimestampAfter(yesterday);

            DailyReportDTO report = calculateDailyStatistics(readings);

            // Emitir evento DailyReportGenerated
            notificacionProducer.enviarNotificacion(
                    "Reporte diario generado: " + report.getDate(),
                    "DailyReportGenerated"
            );

            System.out.println("Reporte diario generado: " + report);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Tarea programada: Verificación de sensores inactivos cada 6 horas
    public void checkInactiveSensors() {
        try {
            LocalDateTime threshold = LocalDateTime.now().minusHours(24);
            List<String> activeSensors = sensorReadingRepository.findActiveSensorsAfter(threshold);

            List<String> expectedSensors = Arrays.asList("S001", "S002", "S003", "S004", "S005");

            for (String expectedSensor : expectedSensors) {
                if (!activeSensors.contains(expectedSensor)) {
                    // Emitir evento SensorInactiveAlert
                    notificacionProducer.enviarNotificacion(
                            "Sensor inactivo detectado: " + expectedSensor,
                            "SensorInactiveAlert"
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private DailyReportDTO calculateDailyStatistics(List<SensorReading> readings) {
        Map<String, List<Double>> readingsByType = readings.stream()
                .collect(Collectors.groupingBy(
                        SensorReading::getType,
                        Collectors.mapping(SensorReading::getValue, Collectors.toList())
                ));

        DailyReportDTO report = new DailyReportDTO();
        report.setDate(LocalDate.now().toString());

        for (Map.Entry<String, List<Double>> entry : readingsByType.entrySet()) {
            String type = entry.getKey();
            List<Double> values = entry.getValue();

            SensorStatistics stats = new SensorStatistics();
            stats.setType(type);
            stats.setAverage(values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));
            stats.setMax(values.stream().mapToDouble(Double::doubleValue).max().orElse(0.0));
            stats.setMin(values.stream().mapToDouble(Double::doubleValue).min().orElse(0.0));
            stats.setCount(values.size());

            report.addStatistics(stats);
        }

        return report;
    }
}