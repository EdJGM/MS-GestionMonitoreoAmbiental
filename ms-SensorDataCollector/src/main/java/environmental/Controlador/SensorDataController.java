package environmental.Controlador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import environmental.Services.SensorDataService;
import environmental.dto.ResponseDTO;
import environmental.dto.SensorReadingDTO;

@RestController
@RequestMapping("/sensor-readings")
public class SensorDataController {

    @Autowired
    private SensorDataService sensorDataService;

    @PostMapping
    public ResponseEntity<ResponseDTO> createSensorReading(@RequestBody SensorReadingDTO data) {
        ResponseDTO response = sensorDataService.saveSensorReading(data);

        if (response.getMessage().startsWith("Error:")) {
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sensorId}")
    public ResponseEntity<ResponseDTO> getSensorReadings(@PathVariable String sensorId) {
        return ResponseEntity.ok(sensorDataService.getSensorReadings(sensorId));
    }
}