package br.com.asa.calma;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CalmaApiApplication {

  public static void main(String[] args) {
    SpringApplication.run(CalmaApiApplication.class, args);
  }
}
