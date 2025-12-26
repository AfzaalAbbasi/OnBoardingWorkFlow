package com.wallet.onboarding.onboarding;

import io.camunda.zeebe.spring.client.annotation.Deployment;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
@Deployment(resources = "classpath*:/processes/**/*.bpmn")
public class OnboardingApplication extends SpringBootServletInitializer {

	public static void main(String[] args) {
		SpringApplication.run(OnboardingApplication.class, args);
	}

}
