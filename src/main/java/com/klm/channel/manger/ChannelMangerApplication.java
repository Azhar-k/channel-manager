package com.klm.channel.manger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ChannelMangerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChannelMangerApplication.class, args);
	}

}
