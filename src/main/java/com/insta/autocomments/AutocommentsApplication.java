package com.insta.autocomments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AutocommentsApplication {

	public static void main(String[] args) {
		SpringApplication.run(AutocommentsApplication.class, args);
	}

}
