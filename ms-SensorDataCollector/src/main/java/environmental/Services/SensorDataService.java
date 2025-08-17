package environmental.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import environmental.Repository.SensorReadingRepository;
import environmental.dto.NewSensorReadingEventDTO;
import environmental.dto.ResponseDTO;
import environmental.dto.SensorReadingDTO;
import environmental.entity.SensorReading;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SensorDataService {

    @Autowired
    private SensorReadingRepository repository;

    @Autowired
    private SensorDataProducer producer;

    @Autowired
    private LocalEventStore localEventStore;

    public ResponseDTO saveSensorReading(SensorReadingDTO dto) {
        // Validaciones
        if (dto.getValue() > 60.0 && "temperature".equals(dto.getType())) {
            return new ResponseDTO("Error: Temperatura fuera de rango válido", null);
        }

        SensorReading reading = new SensorReading();
        reading.setSensorId(dto.getSensorId());
        reading.setType(dto.getType());
        reading.setValue(dto.getValue());
        reading.setTimestamp(LocalDateTime.parse(dto.getTimestamp()));

        SensorReading saved = repository.save(reading);

        // Enviar evento NewSensorReadingEvent
        NewSensorReadingEventDTO eventDTO = new NewSensorReadingEventDTO(
                "EVT-" + System.currentTimeMillis(),
                saved.getSensorId(),
                saved.getType(),
                saved.getValue(),
                saved.getTimestamp().toString()
        );

        producer.sendNewSensorReadingEvent(eventDTO);

        return new ResponseDTO("Lectura de sensor guardada correctamente", saved);
    }

    public ResponseDTO getSensorReadings(String sensorId) {
        List<SensorReading> readings = repository.findBySensorIdOrderByTimestampDesc(sensorId);
        return new ResponseDTO("Lecturas del sensor " + sensorId, readings);
    }

}