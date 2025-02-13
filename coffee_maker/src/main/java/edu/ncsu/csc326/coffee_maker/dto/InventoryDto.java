package edu.ncsu.csc326.coffee_maker.dto;

import java.util.Map;

/**
 * Used to transfer Inventory data between the client and server.  
 * This class will serve as the response in the REST API.
 */
public class InventoryDto {
    
    /** id for inventory entry */
    private Long id;
    
    /** ingredients' map (quantity, name) **/
    private Map<String, Integer> ingredients;
    
    /** 
     * Default InventoryDto constructor.
     */
    public InventoryDto() {}
    
    /**
     * Constructs an InventoryDto object from field values.
     * @param id inventory id
     * @param ingredients map of ingredient quantities and names
     */
    public InventoryDto(Long id, Map<String, Integer> ingredients) {
        super();
        this.id = id;
        this.ingredients = ingredients;
    }

    /**
     * Gets the inventory id.
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the inventory id.
     * @param id the id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the ingredients map.
     * @return the ingredients map
     */
    public Map<String, Integer> getIngredients() {
        return ingredients;
    }

    /**
     * Set the ingredients map.
     * @param ingredients the map of ingredients
     */
    public void setIngredients(Map<String, Integer> ingredients) {
        this.ingredients = ingredients;
    }

    /**
     * Adds an ingredient to the ingredients map.
     * @param quantity the quantity of the ingredient
     * @param name the name of the ingredient
     */
    public void addIngredient(Integer quantity, String name) {
        this.ingredients.put(name, quantity);
    }
}
