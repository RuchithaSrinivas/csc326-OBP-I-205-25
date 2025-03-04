package edu.ncsu.csc326.coffee_maker.services;

import java.util.List;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;

/**
 * Interface defining the recipe behaviors.
 */
public interface RecipeService {
	
	/**
	 * Creates a recipe with the given information.
	 * @param recipeDto recipe to create
	 * @return created recipe
	 */
	RecipeDto createRecipe(RecipeDto recipeDto);
	
	/**
	 * Returns the recipe with the given id.
	 * @param recipeId recipe's id
	 * @return the recipe with the given id
	 */
	RecipeDto getRecipeById(Long recipeId);
	
	/**
	 * Returns the recipe with the given name
	 * @param recipeName recipe's name
	 * @return the recipe with the given name.
	 */
	RecipeDto getRecipeByName(String recipeName);
	
	/**
	 * Returns true if the recipe already exists in the database.
	 * @param recipeName recipe's name to check
	 * @return true if already in the database
	 */
	boolean isDuplicateName(String recipeName);
	
	/**
	 * Returns a list of all the recipes
	 * @return all the recipes
	 */
	List<RecipeDto> getAllRecipes();
	
	/**
	 * Updates the recipe with the given id with the recipe information
	 * @param recipeId id of recipe to update
	 * @param recipeDto values to update
	 * @return updated recipe
	 */
	RecipeDto updateRecipe(Long recipeId, RecipeDto recipeDto);
	
	/**
	 * Deletes the recipe with the given id
	 * @param recipeId recipe's id
	 */
	void deleteRecipe(Long recipeId);
	
	/**
	 * Adds new ingredients to the specified recipe.
	 * 
	 * @param recipeId id of the recipe to which ingredients should be added.
	 * @param newIngredients list of ingredients to add.
	 * @return updated recipe DTO with the new ingredients.
	 */
	RecipeDto addIngredientsToRecipe(Long recipeId, List<IngredientDto> newIngredients);
	
	/**
	 * Deletes an ingredient from the specified recipe.
	 * 
	 * @param recipeId id of the recipe from which the ingredient should be removed.
	 * @param ingredientId idd of the ingredient to be deleted.
	 */
	void deleteIngredient(Long recipeId, Long ingredientId);
	
	/**
	 * Updates the quantity of an ingredient in a recipe.
	 * 
	 * @param recipeId id of the recipe in which the ingredient quantity should be updated.
	 * @param ingredientId id of the ingredient whose quantity needs to be updated.
	 * @param newQuantity updated quantity of the ingredient.
	 * @return updated recipe DTO with the modified ingredient quantity.
	 */
	RecipeDto updateIngredientQuantity(Long recipeId, Long ingredientId, int newQuantity);

}
