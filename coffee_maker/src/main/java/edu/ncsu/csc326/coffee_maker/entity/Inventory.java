package edu.ncsu.csc326.coffee_maker.entity;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;

/**
 * Inventory for the coffee maker. Inventory is a Data Access Object (DAO) tied
 * to the database using Hibernate libraries. InventoryRepository provides the
 * methods for database CRUD operations.
 */
@Entity
public class Inventory {

    /** id for inventory entry */
    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    private Long                 id;

    /** HashMap of ingredients with quantity as key and name as value */
    @ElementCollection
    @CollectionTable ( name = "inventory_ingredients", joinColumns = @JoinColumn ( name = "inventory_id" ) )
    @MapKeyColumn ( name = "ingredient_name" ) // String key (ingredient name)
    @Column ( name = "quantity" ) // Integer value (quantity)
    private Map<String, Integer> ingredients = new HashMap<>();

    /**
     * Empty constructor for Hibernate
     */
    public Inventory () {
        // Intentionally empty so that Hibernate can instantiate
        // Inventory object.
    }

    /**
     * Creates an Inventory with all fields
     *
     * @param id
     *            inventory's id
     * @param ingredients
     *            - HashMap of ingredients (quantity, name)
     */
    public Inventory ( final Long id, final HashMap<String, Integer> ingredients ) {
        this.id = id;
        this.ingredients = ingredients;
    }

    /**
     * Returns the ID of the entry in the DB
     *
     * @return long
     */
    public Long getId () {
        return id;
    }

    /**
     * Set the ID of the Inventory (Used by Hibernate)
     *
     * @param id
     *            the ID
     */
    public void setId ( final Long id ) {
        this.id = id;
    }

    public Map<String, Integer> getIngredients () {
        return ingredients;
    }

    public void setIngredients ( final Map<String, Integer> ingredients ) {
        this.ingredients = ingredients;
    }

    /**
     * Adds an ingredient to the inventory
     *
     * @param quantity
     *            the quantity of the ingredient
     * @param name
     *            the name of the ingredient
     */
    public void addIngredient ( final Integer quantity, final String name ) {
        if ( this.ingredients == null ) {
            this.ingredients = new HashMap<>();
        }
        this.ingredients.put( name, quantity );
    }
}
