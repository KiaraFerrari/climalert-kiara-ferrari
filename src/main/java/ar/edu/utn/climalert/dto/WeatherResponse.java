package ar.edu.utn.climalert.dto;

import lombok.Data;

@Data
public class WeatherResponse {

  private LocationDTO location;

  private CurrentDTO current;
}