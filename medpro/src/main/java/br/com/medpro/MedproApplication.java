package br.com.medpro;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MedproApplication {

	public static void main(String[] args) {
		// Horários da clínica (07:00-19:00, antecedências) seguem o fuso de Brasília,
		// mesmo em servidores configurados em UTC, como o Render.
		TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
		SpringApplication.run(MedproApplication.class, args);
	}

}
