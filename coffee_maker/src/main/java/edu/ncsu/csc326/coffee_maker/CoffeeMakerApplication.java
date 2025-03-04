package edu.ncsu.csc326.coffee_maker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Class for Coffee Maker Application
 */
@SpringBootApplication
public class CoffeeMakerApplication {

    /**
     * Default constructor
     */
    public CoffeeMakerApplication () {
        super();
    }

    /**
     * Main function of the class
     *
     * @param args
     *            is a list of String type arguments
     */
    public static void main ( final String[] args ) {
        SpringApplication.run( CoffeeMakerApplication.class, args );
    }

}
