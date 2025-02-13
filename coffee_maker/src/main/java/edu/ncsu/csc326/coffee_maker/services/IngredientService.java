package edu.ncsu.csc326.coffee_maker.services;

import java.util.List;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;

/**
 * Service interface for managing {@link Ingredient} entities.
 *
 * This interface defines various methods for performing operations such as
 * adding, retrieving, updating, and deleting ingredients. These methods work
 * with {@link IngredientDto} objects for transferring data between different
 * layers of the application.
 *
 */
public interface IngredientService {
    /**
     * Adds a new ingredient.
     *
     * @param ingredientDto
     *            the {@link IngredientDto} containing the ingredient data
     * @return the added {@link IngredientDto}
     */
    IngredientDto addIngredient ( IngredientDto ingredientDto );

    /**
     * Retrieves an ingredient by its name.
     *
     * @param name
     *            the name of the ingredient
     * @return the {@link IngredientDto} corresponding to the given name
     */
    IngredientDto getIngredientByName ( String name );

    /**
     * Checks if an ingredient with the given name already exists.
     *
     * @param ingredientName
     *            the name of the ingredient to check
     * @return true if an ingredient with the given name exists, otherwise false
     */
    boolean isDuplicateName ( String ingredientName ); // Now explicitly added

    /**
     * Deletes an ingredient by its ID.
     *
     * @param ingredientId
     *            the ID of the ingredient to delete
     */
    void deleteIngredient ( Long ingredientId );

    /**
     * Deletes all ingredients.
     */
    void deleteAllIngredients ();

    /**
     * Retrieves a list of all ingredients.
     *
     * @return a list of all {@link IngredientDto}s
     */
    List<IngredientDto> getAllIngredients ();

    /**
     * Retrieves an ingredient by its ID.
     *
     * @param ingredientId
     *            the ID of the ingredient to retrieve
     * @return the {@link IngredientDto} corresponding to the given ID
     */
    IngredientDto getIngredientById ( Long ingredientId );

    /**
     * Creates a new ingredient.
     *
     * @param ingredientDto
     *            the {@link IngredientDto} containing the ingredient data
     * @return the created {@link IngredientDto}
     */
    IngredientDto createIngredient ( IngredientDto ingredientDto );

}
