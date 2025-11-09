package com.sathyam.eventbus;

import com.sathyam.eventbus.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EventbusApplication {

	public static void main(String[] args) {
		try {
			SpringApplication.run(EventbusApplication.class, args);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
