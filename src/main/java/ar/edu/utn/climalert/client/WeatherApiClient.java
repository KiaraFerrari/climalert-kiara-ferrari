package ar.edu.utn.climalert.client;
import ar.edu.utn.climalert.dto.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class WeatherApiClient {

  private final RestClient restClient = RestClient.create();

  @Value("${weather.api.url}")
  private String url;

  @Value("${weather.api.key}")
  private String apiKey;

  @Value("${weather.api.location}")
  private String location;

  public WeatherResponse getCurrentWeather() {

    String requestUrl = url
        + "?key=" + apiKey
        + "&q=" + location;

    return restClient.get()
        .uri(requestUrl)
        .retrieve()
        .body(WeatherResponse.class);
  }
}