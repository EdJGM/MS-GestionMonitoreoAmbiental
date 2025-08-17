package ec.edu.espe.ms_environmental.controllers;

import ec.edu.espe.ms_environmental.dto.ResponseDTO;
import ec.edu.espe.ms_environmental.entities.Alert;
import ec.edu.espe.ms_environmental.repositories.AlertRepository;
import ec.edu.espe.ms_environmental.services.EnvironmentalAnalyzerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alerts")
public class AnalysisController {

    @Autowired
    private EnvironmentalAnalyzerService analyzerService;

    @Autowired
    private AlertRepository alertRepository;

    @GetMapping
    public ResponseEntity<ResponseDTO> getAllAlerts() {
        try {
            List<Alert> alerts = alertRepository.findAll();
            return ResponseEntity.ok(new ResponseDTO("Lista de alertas obtenida correctamente", alerts));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ResponseDTO("Error al obtener alertas: " + e.getMessage(), null));
        }
    }

    @PostMapping("/generate-daily-report")
    public ResponseEntity<ResponseDTO> generateDailyReport() {
        try {
            analyzerService.generateDailyReport();
            return ResponseEntity.ok(new ResponseDTO("Reporte diario generado correctamente", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ResponseDTO("Error al generar reporte diario: " + e.getMessage(), null));
        }
    }

    @PostMapping("/check-inactive-sensors")
    public ResponseEntity<ResponseDTO> checkInactiveSensors() {
        try {
            analyzerService.checkInactiveSensors();
            return ResponseEntity.ok(new ResponseDTO("Verificación de sensores inactivos completada", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ResponseDTO("Error al verificar sensores inactivos: " + e.getMessage(), null));
        }
    }
}