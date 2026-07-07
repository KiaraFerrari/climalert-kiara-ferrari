package ar.edu.utn.climalert.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CurrentDTO {

  @JsonProperty("temp_c")
  private Double temperature;

  private Integer humidity;
}