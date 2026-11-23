package br.fixforme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada. Rodar esta classe sobe o servidor em http://localhost:8080
 * e serve tudo que está em src/main/resources/static (as telas HTML, CSS e JS).
 * Abra http://localhost:8080/login.html
 */
@SpringBootApplication
public class FixForMeApplication {

    public static void main(String[] args) {
        SpringApplication.run(FixForMeApplication.class, args);
    }
}
