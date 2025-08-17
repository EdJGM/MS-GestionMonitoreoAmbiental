package ec.edu.espe.ms_environmental.repositories;

import ec.edu.espe.ms_environmental.entities.Alert;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByTimestampAfter(LocalDateTime timestamp);
    List<Alert> findBySensorIdOrderByTimestampDesc(String sensorId);
}