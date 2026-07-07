package ar.edu.utn.climalert.scheduler;

import ar.edu.utn.climalert.entity.WeatherRecord;
import ar.edu.utn.climalert.service.WeatherService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class WeatherScheduler {

  private final WeatherService weatherService;

  public WeatherScheduler(WeatherService weatherService) {
    this.weatherService = weatherService;
  }

  //cada 5 minutos
  @Scheduled(fixedRate = 300000)
  public void recolectarDatosClima() {
    System.out.println("Iniciando descarga periódica de datos desde WeatherAPI...");
    weatherService.saveCurrentWeather();
    System.out.println("Datos climáticos almacenados correctamente en la base de datos H2.");
  }

  //cada 1 minuto
  @Scheduled(fixedRate = 60000)
  public void analizarAlertasPeriodicas() {
    System.out.println("Analizando la última información disponible del clima para alertas...");

    WeatherRecord ultimoRegistro = weatherService.getLatestWeather();

    if (ultimoRegistro != null) {
      weatherService.evaluarAlerta(ultimoRegistro, null);
    } else {
      System.out.println("No se encontraron registros climáticos en la base de datos para analizar.");
    }
  }
}