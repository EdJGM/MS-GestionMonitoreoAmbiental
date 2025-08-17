package environmental.Services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import environmental.dto.NewSensorReadingEventDTO;
import environmental.dto.SystemEventDTO;

import java.time.LocalDateTime;

@Service
public class SensorDataProducer {

    @Autowired
    private RabbitTemplate template;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private LocalEventStore localEventStore;

    public void sendNewSensorReadingEvent(NewSensorReadingEventDTO event) {
        try {
            String json = mapper.writeValueAsString(event);

            // Log del evento
            System.out.println("=== EVENTO NewSensorReadingEvent ===");
            System.out.println(json);
            System.out.println("===================================");

            template.convertAndSend("sensor.data.cola", json);
        } catch (Exception e) {
            // Almacenar localmente si RabbitMQ está caído
            try {
                String json = mapper.writeValueAsString(event);
                localEventStore.storeEvent(json);
                sendSystemOfflineEvent();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void sendSystemOfflineEvent() {
        SystemEventDTO systemEvent = new SystemEventDTO(
                "SYS-" + System.currentTimeMillis(),
                "SystemOfflineEvent",
                LocalDateTime.now().toString()
        );
        localEventStore.storeEvent(systemEvent.toString());
    }
}