package edu.ncsu.csc326.coffee_maker.dto;

import java.util.ArrayList;
import java.util.List;

import edu.ncsu.csc326.coffee_maker.entity.Ingredient;

/**
 * Used to transfer Recipe data between the client and server.  
 * This class will serve as the response in the REST API.
 */
public class RecipeDto {

	/** Recipe Id */
    private Long id;

    /** Recipe name */
    private String  name;

    /** Recipe price */
    private Integer price;

    /** List of ingredients */
    private List<Ingredient> ingredients;
    
    /**
     * Default constructor for Recipe.
     */
    public RecipeDto() {
    	this.ingredients = new ArrayList<>();
    }
    
    /**
     * Creates a recipe DTO from field values.
     * @param id recipe's id
     * @param name recipe's name
     * @param price recipe's price
     * @param ingredients - list of ingredients which is used to make this recipe
     */
    public RecipeDto(Long id, String name, Integer price, List<Ingredient> ingredients) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.ingredients = ingredients;
    }

    /**
     * Gets the recipe id.
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the recipe id.
     * @param id the id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the recipe's name.
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the recipe name.
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the recipe's price.
     * @return the price
     */
    public Integer getPrice() {
        return price;
    }

    /**
     * Sets the recipe price.
     * @param price the price to set
     */
    public void setPrice(Integer price) {
        this.price = price;
    }

    /**
     * Gets the list of ingredients.
     * @return the ingredients
     */
    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    /**
     * Adds an ingredient to the recipe DTO.
     * @param ingredient the ingredient to add
     */
    public void addIngredient(Ingredient ingredient) {
        this.ingredients.add(ingredient);
    }
}