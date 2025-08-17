package ec.edu.espe.ms_environmental.repositories;

import ec.edu.espe.ms_environmental.entities.SensorReading;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {
    List<SensorReading> findBySensorIdOrderByTimestampDesc(String sensorId);
    List<SensorReading> findByTimestampAfter(LocalDateTime timestamp);

    @Query("SELECT DISTINCT sr.sensorId FROM SensorReading sr WHERE sr.timestamp > :threshold")
    List<String> findActiveSensorsAfter(@Param("threshold") LocalDateTime threshold);
}