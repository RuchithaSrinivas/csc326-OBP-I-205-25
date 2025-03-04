package edu.ncsu.csc326.coffee_maker.entity;


import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Recipe for the coffee maker. Recipe is a Data Access Object (DAO) is tied to the database using
 * Hibernate libraries. RecipeRepository provides the methods for database CRUD operations.
 */
@Entity
@Table(name = "recipes")
public class Recipe {

    /** Recipe id */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Recipe name */
    private String name;

    /** Recipe price */
    private Integer price;


    /** List of ingredients */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Ingredient> ingredients;

	/**
	 * Sets value an fills up list of ingredients
	 * @param ingredients the ingredients to set
	 */
	public void setIngredients(List<Ingredient> ingredients) {
		this.ingredients = ingredients;
	}

	/**
     * Creates a default recipe for the coffee maker.
     */
    public Recipe() {
        this.name = "";
        this.ingredients = new ArrayList<>();
    }

    /**
     * Creates a recipe from all the fields.
     * @param id - id of the recipe
     * @param name - name of the recipe
     * @param price - price of the recipe
     * @param ingredients - ingredients needed to make this recipe
     */
    public Recipe(Long id, String name, Integer price, List<Ingredient> ingredients) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.ingredients = ingredients;
    }

    /**
     * Get the ID of the Recipe
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the ID of the Recipe (Used by Hibernate)
     */
    private void setId(final Long id) {
        this.id = id;
    }

    /**
     * Returns name of the recipe.
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the recipe name.
     * @param name - name of the recipe
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * Returns the price of the recipe. 
     * @return the price
     */
    public Integer getPrice() {
        return price;
    }

    /**
     * Sets the recipe price.
     * @param price - price of the recipe
     */
    public void setPrice(final Integer price) {
        this.price = price;
    }

    /**
     * Returns the list of ingredients.
     * @return the ingredients
     */
    public List<Ingredient> getIngredients() {
        return ingredients;
    }
    
    /**
     * Updates the list of ingredients.
     * Not to be confused with "setIngredients"
     * @param ingredients - the list of ingredients
     */
    public void updateIngredients(List<Ingredient> ingredients) {
    	this.ingredients = ingredients;
    }

    /**
     * Adds an ingredient to the recipe.
     * @param ingredient the ingredient to add
     */
    public void addIngredient(Ingredient ingredient) {
        this.ingredients.add(ingredient);
    }
}