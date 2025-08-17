package ec.edu.espe.ms_environmental.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.espe.ms_environmental.dto.AlertDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AlertProducer {

    @Autowired
    private RabbitTemplate template;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private LocalEventStore localEventStore;

    public void sendAlert(AlertDTO alert) {
        try {
            String json = mapper.writeValueAsString(alert);
            template.convertAndSend("alerts_cola", json);
        } catch (Exception e) {
            // Almacenar localmente si RabbitMQ está caído
            try {
                String json = mapper.writeValueAsString(alert);
                localEventStore.storeEvent(json);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}