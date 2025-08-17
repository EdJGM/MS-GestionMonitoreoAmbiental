package ec.edu.espe.ms_environmental.config;

import ec.edu.espe.ms_environmental.services.EnvironmentalAnalyzerService;
import ec.edu.espe.ms_environmental.services.RelojProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class SchedulerConfig {
    @Autowired
    private RelojProducer relojProducer;

    @Autowired
    private EnvironmentalAnalyzerService environmentalAnalyzerService;

    @Scheduled(fixedRate = 10000)
    public void reportarHora(){
        try {
            relojProducer.enviarHora();
            System.out.println("Nodo: ms-EnvironmentalAnalizer -> Enviando hora");
        } catch (Exception e) {
            System.out.println("Error al reportar la hora: " + e.getMessage());
        }
    }

    @Scheduled(fixedRate = 86400000) // 24 horas
    public void generateDailyReport() {
        environmentalAnalyzerService.generateDailyReport();
    }

    @Scheduled(fixedRate = 21600000) // 6 horas
    public void checkInactiveSensors() {
        environmentalAnalyzerService.checkInactiveSensors();
    }
}
