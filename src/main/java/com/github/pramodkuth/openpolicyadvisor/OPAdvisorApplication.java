package com.github.pramodkuth.openpolicyadvisor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//@SpringBootApplication(scanBasePackages = {"com.example.multiagent", "com.github.pramodkuth.openpolicyadvisor"})
@SpringBootApplication(scanBasePackages = {
    "com.github.pramodkuth.openpolicyadvisor",
    "com.example.multiagent"
})
public class OPAdvisorApplication {

	public static void main(String[] args) {
		SpringApplication.run(OPAdvisorApplication.class, args);
	}

}
