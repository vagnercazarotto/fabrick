package com.vacazarotto.fabrick.demo;

import com.vacazarotto.fabrick.demo.asteroids.nasa.NasaNeoProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import com.vacazarotto.fabrick.demo.asteroids.nasa.NasaNeoMapper;

@SpringBootApplication
@EnableConfigurationProperties(NasaNeoProperties.class)
@org.springframework.cache.annotation.EnableCaching

public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	@Bean
	public NasaNeoMapper nasaNeoMapper() {
		return new NasaNeoMapper();
	}

}
