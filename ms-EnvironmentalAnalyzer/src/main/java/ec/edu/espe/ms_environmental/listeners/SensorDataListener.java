package ec.edu.espe.ms_environmental.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.espe.ms_environmental.dto.SensorReadingDTO;
import ec.edu.espe.ms_environmental.services.EnvironmentalAnalyzerService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SensorDataListener {

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private EnvironmentalAnalyzerService environmentalAnalyzerService;

    @RabbitListener(queues = "sensor.data.cola")
    public void processSensorData(String mensajeJson) {
        try {
            SensorReadingDTO dto = mapper.readValue(mensajeJson, SensorReadingDTO.class);
            // Delegar el análisis y almacenamiento de alertas al servicio
            environmentalAnalyzerService.processNewSensorReading(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}