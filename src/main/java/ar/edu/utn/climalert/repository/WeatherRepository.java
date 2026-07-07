package ar.edu.utn.climalert.repository;

import ar.edu.utn.climalert.entity.WeatherRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeatherRepository extends JpaRepository<WeatherRecord, Long> {

  WeatherRecord findTopByOrderByTimestampDesc();

}