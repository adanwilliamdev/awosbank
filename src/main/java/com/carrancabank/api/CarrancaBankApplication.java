package com.carrancabank.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class CarrancaBankApplication {

    static {
        // Datas são gravadas como LocalDateTime: fixa o horário de Brasília mesmo em servidor em UTC.
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
    }

    public static void main(String[] args) {
        SpringApplication.run(CarrancaBankApplication.class, args);
    }
}