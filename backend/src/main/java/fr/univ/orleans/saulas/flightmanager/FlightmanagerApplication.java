package fr.univ.orleans.saulas.flightmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée principal de l'application Spring Boot Flight Manager.
 */
@SpringBootApplication
public class FlightmanagerApplication {

	/**
	 * Constructeur par défaut de l'application.
	 */
	public FlightmanagerApplication() {
	}

	/**
	 * Démarre le contexte applicatif Spring Boot.
	 *
	 * @param args les arguments passés en ligne de commande
	 */
	public static void main(String[] args) {
		SpringApplication.run(FlightmanagerApplication.class, args);
	}

}
