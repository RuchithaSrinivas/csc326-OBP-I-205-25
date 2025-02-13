package edu.ncsu.csc326.coffee_maker.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity class representing an {@link Ingredient}.
 *
 * <p>
 * This class is mapped to the "ingredients" table in the database and is used
 * to store information about individual ingredients, such as name and amount.
 * </p>
 */

@Entity
@Table ( name = "ingredients" )
public class Ingredient {

    /**
     * The unique identifier for the ingredient.
     */
    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    @Column ( name = "id", nullable = false, updatable = false )
    private Long   id;

    /**
     * The name of the ingredient.
     */
    @Column ( name = "name", nullable = false )
    private String name;

    /**
     * The amount of the ingredient.
     */
    @Column ( name = "amount", nullable = false )
    private int    amount;

    /**
     * Default constructor for Hibernate.
     *
     * This constructor is required by Hibernate for entity instantiation.
     *
     */
    public Ingredient () {
    }

    /**
     * Constructor to initialize an {@link Ingredient} with a specific ID, name,
     * and amount.
     *
     * @param id
     *            the unique identifier of the ingredient
     * @param name
     *            the name of the ingredient
     * @param amount
     *            the amount of the ingredient
     */
    public Ingredient ( final Long id, final String name, final int amount ) {
        this.id = id;
        this.name = name;
        this.amount = amount;
    }

    /**
     * Gets the unique identifier of the ingredient.
     *
     * @return the ID of the ingredient
     */
    public Long getId () {
        return id;
    }

    /**
     * Sets the unique identifier of the ingredient.
     *
     * @param id
     *            the ID of the ingredient
     */
    public void setId ( final Long id ) {
        this.id = id;
    }

    /**
     * Gets the name of the ingredient.
     *
     * @return the name of the ingredient
     */
    public String getName () {
        return name;
    }

    /**
     * Sets the name of the ingredient.
     *
     * @param name
     *            the name of the ingredient
     */
    public void setName ( final String name ) {
        this.name = name;
    }

    /**
     * Gets the amount of the ingredient.
     *
     * @return the amount of the ingredient
     */
    public int getAmount () {
        return amount;
    }

    /**
     * Sets the amount of the ingredient.
     *
     * @param amount
     *            the amount of the ingredient
     */
    public void setAmount ( int amount ) {
        this.amount = amount;
    }
}
