package com.techlab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal (Main) que arranca la API REST.
 * Spring Boot levanta el servidor Tomcat embebido en el puerto 8080.
 */
@SpringBootApplication
public class TechlabEcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TechlabEcommerceApplication.class, args);
        System.out.println("\n==========================================================");
        System.out.println("  TechLab E-commerce API corriendo en http://localhost:8080");
        System.out.println("==========================================================\n");
    }
}
