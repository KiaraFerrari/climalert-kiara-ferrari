package ar.edu.utn.climalert.service;

import ar.edu.utn.climalert.client.WeatherApiClient;
import ar.edu.utn.climalert.dto.WeatherResponse;
import ar.edu.utn.climalert.entity.WeatherRecord;
import ar.edu.utn.climalert.repository.WeatherRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class WeatherService {

  private final WeatherApiClient weatherApiClient;
  private final WeatherRepository weatherRepository;
  private final EmailService emailService; // <-- 1. AGREGAMOS ESTO

  // 2. LO SUMAMOS AL CONSTRUCTOR PARA QUE SPRING LO INYECTE solo
  public WeatherService(WeatherApiClient weatherApiClient,
                        WeatherRepository weatherRepository,
                        EmailService emailService) {
    this.weatherApiClient = weatherApiClient;
    this.weatherRepository = weatherRepository;
    this.emailService = emailService;
  }

  public WeatherRecord saveCurrentWeather() {
    WeatherRecord lastRecord = getLatestWeather();

    WeatherResponse response = weatherApiClient.getCurrentWeather();

    WeatherRecord weatherRecord = WeatherRecord.builder()
        .city(response.getLocation().getName())
        .temperature(response.getCurrent().getTemperature())
        .humidity(response.getCurrent().getHumidity())
        .timestamp(LocalDateTime.now())
        .build();

    WeatherRecord savedRecord = weatherRepository.save(weatherRecord);

    evaluarAlerta(savedRecord, lastRecord);

    return savedRecord;
  }

  public WeatherRecord getLatestWeather() {
    return weatherRepository.findTopByOrderByTimestampDesc();
  }

  public void evaluarAlerta(WeatherRecord actual, WeatherRecord anterior) {
    if (actual == null) {
      return;
    }

    boolean esTemperaturaCritica = actual.getTemperature() > 35.0;
    boolean esHumedadCritica = actual.getHumidity() > 60.0;

    if (esTemperaturaCritica && esHumedadCritica) {
      System.out.println("[ALERTA CRÍTICA] Condiciones climáticas peligrosas detectadas en " + actual.getCity());
      System.out.println("   Temperatura: " + actual.getTemperature() + "°C (Superior a 35°C)");
      System.out.println("   Humedad: " + actual.getHumidity() + "% (Superior a 60%)");

      double tempAnterior = (anterior != null) ? anterior.getTemperature() : actual.getTemperature();

      emailService.enviarAlertaMeteorologica(
          actual.getCity(),
          actual.getTemperature(),
          tempAnterior,
          actual.getHumidity()
      );
    } else {
      System.out.println(" Condiciones normales en " + actual.getCity() +
          " (Temp: " + actual.getTemperature() + "°C, Humedad: " + actual.getHumidity() + "%). No se requiere alerta.");
    }
  }

}