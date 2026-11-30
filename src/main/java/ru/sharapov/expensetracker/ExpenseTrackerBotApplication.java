package ru.sharapov.expensetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ExpenseTrackerBotApplication {

	public static void main(String[] args) {
		SpringApplication.run(ExpenseTrackerBotApplication.class, args);
	}
}