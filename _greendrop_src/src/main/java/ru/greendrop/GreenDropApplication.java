package ru.greendrop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class GreenDropApplication {
    public static void main(String[] args) {
        // Разрешает логин и пароль для прокси при HTTPS-туннеле; без этого JDK их не отправляет.
        System.setProperty("jdk.http.auth.tunneling.disabledSchemes", "");
        SpringApplication.run(GreenDropApplication.class, args);
    }
}
