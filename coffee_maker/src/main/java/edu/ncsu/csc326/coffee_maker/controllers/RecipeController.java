package edu.ncsu.csc326.coffee_maker.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.services.RecipeService;

/**
 * Controller for Recipes.
 */
@CrossOrigin("*")
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

	/**
	 * Default constructor
	 * @param recipeService - instance of RecipeService
	 */
	public RecipeController(RecipeService recipeService) {
		super();
		this.recipeService = recipeService;
	}

	/** Connection to RecipeService */
	@Autowired
	private RecipeService recipeService;
	
	/**
     * REST API method to provide GET access to all recipes in the system
     *
     * @return JSON representation of all recipes
     */
    @GetMapping
    public List<RecipeDto> getRecipes () {
        return recipeService.getAllRecipes();
    }
    
    /**
     * REST API method to provide GET access to a specific recipe, as indicated
     * by the path variable provided (the name of the recipe desired)
     *
     * @param name
     *            recipe name
     * @return response to the request
     */
    @GetMapping("{name}")
    public ResponseEntity<RecipeDto> getRecipe ( @PathVariable("name") String name ) {
        RecipeDto recipeDto = recipeService.getRecipeByName(name);
        return ResponseEntity.ok(recipeDto);
    }
    
    /**
     * REST API method to provide POST access to the Recipe model. 
     *
     * @param recipeDto
     *            The valid Recipe to be saved.
     * @return ResponseEntity indicating success if the Recipe could be saved to
     *         the inventory, or an error if it could not be
     */
    @PostMapping
    public ResponseEntity<RecipeDto> createRecipe(@RequestBody RecipeDto recipeDto) {
    	if (recipeService.isDuplicateName(recipeDto.getName())) {
    		return new ResponseEntity<>(recipeDto, HttpStatus.CONFLICT);
    	}
    	if (recipeDto.getPrice() < 0) {
    		return new ResponseEntity<>(recipeDto, HttpStatus.CONFLICT);
    	}
    	if (recipeDto.getIngredients().size() <= 0 || recipeDto.getIngredients().isEmpty()) {
    		return new ResponseEntity<>(recipeDto, HttpStatus.CONFLICT);
    	}
    	if (recipeService.getAllRecipes().size() < 3) {
    		RecipeDto savedRecipeDto = recipeService.createRecipe(recipeDto);
    		return ResponseEntity.ok(savedRecipeDto);
    	} else {
    		return new ResponseEntity<>(recipeDto, HttpStatus.INSUFFICIENT_STORAGE);
    	}
    }
    
    /**
     * REST API method to allow deleting a Recipe from the CoffeeMaker's
     * Inventory, by making a DELETE request to the API endpoint and indicating
     * the recipe to delete (as a path variable)
     *
     * @param recipeId - The id of the Recipe to delete
     * @return Success if the recipe could be deleted; an error if the recipe
     *         does not exist
     */
    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteRecipe(@PathVariable("id") Long recipeId) {
    	recipeService.deleteRecipe(recipeId);
    	return ResponseEntity.ok("Recipe deleted successfully.");
    }
    
    /**
     * REST API method to allow updating a Recipe from the list of recipes.
     * Makes a PUT request to the API endpoint and indicates to update the selected recipe (path variable) 
     * to have the contents of the new recipe DTO which is passed in the request body
     * @param recipeId - id of the recipe
     * @param recipeDto - the selected recipe will be updated to have the contents of this recipe DTO 
     * @return Success if the recipe could be updated; an error if the recipe price or ingredients are invalid
     */
    @PutMapping("/{id}/update-recipe")
    public ResponseEntity<RecipeDto> updateRecipe(@PathVariable("id") Long recipeId, @RequestBody RecipeDto recipeDto) {
    	if (recipeDto.getPrice() < 0) {
    		return new ResponseEntity<>(recipeDto, HttpStatus.CONFLICT);
    	}
    	if (recipeDto.getIngredients().size() <= 0 || recipeDto.getIngredients().isEmpty()) {
    		return new ResponseEntity<>(recipeDto, HttpStatus.CONFLICT);
    	}
    	RecipeDto savedRecipeDto = recipeService.updateRecipe(recipeId, recipeDto);
		return ResponseEntity.ok(savedRecipeDto);
    }
    
    /**
     * REST API method to add one or two ingredients to an existing recipe.
     * If the number of ingredients exceeds two or if the units are invalid, an error is returned.
     *
     * @param recipeId
     *            The ID of the recipe to which ingredients should be added.
     * @param ingredients
     *            The list of ingredients to add, provided in the request body.
     * @return The updated recipe with the new ingredients if successful; 
     *         an error response if fails.
     */
    @PostMapping("/{recipeId}/add-ingredients")
    public ResponseEntity<RecipeDto> addIngredients(@PathVariable Long recipeId, @RequestBody List<IngredientDto> ingredients) {
    	RecipeDto recipeDto = new RecipeDto();
        try {
            recipeDto = recipeService.addIngredientsToRecipe(recipeId, ingredients);
            return ResponseEntity.ok(recipeDto);
        } catch (IllegalArgumentException e) {
        	return new ResponseEntity<>(recipeDto, HttpStatus.INSUFFICIENT_STORAGE);
        }
    }

    /**
     * REST API method to delete an ingredient from a recipe.
     * User can make a DELETE request to this endpoint with the recipe ID and 
     * ingredient ID to remove the specified ingredient from the recipe.
     *
     * @param recipeId
     *            The ID of the recipe from which the ingredient should be removed.
     * @param ingredientId
     *            The ID of the ingredient to be deleted.
     * @return A success message if the ingredient is deleted successfully; 
     *         an error message if the ingredient does not exist in the recipe.
     */
    @DeleteMapping("/{recipeId}/delete-ingredient/{ingredientId}")
    public ResponseEntity<String> deleteIngredient(@PathVariable Long recipeId, @PathVariable Long ingredientId) {
    	recipeService.deleteIngredient(recipeId, ingredientId);
    	return ResponseEntity.ok("Ingredient deleted successfully.");
    }

    /**
     * REST API method to update the quantity of an ingredient in a recipe.
     * PUT request to this endpoint with the recipe ID, 
     * ingredient ID, and the new quantity value. If the quantity is invalid error response is returned.
     *
     * @param recipeId
     *            The ID of the recipe in which the ingredient quantity should be updated.
     * @param ingredientId
     *            The ID of the ingredient whose quantity needs to be updated.
     * @param quantity
     *            The new quantity of the ingredient.
     * @return The updated recipe with the modified ingredient quantity if successful; 
     *         an error response if the operation fails.
     */
    @PutMapping("/{recipeId}/update-ingredient/{ingredientId}")
    public ResponseEntity<RecipeDto> updateIngredientQuantity(
            @PathVariable Long recipeId, @PathVariable Long ingredientId, @RequestParam int quantity) {
    	RecipeDto recipeDto = new RecipeDto();
        try {
        	recipeDto = recipeService.updateIngredientQuantity(recipeId, ingredientId, quantity);
            return ResponseEntity.ok(recipeDto);
        } catch (IllegalArgumentException e) {
        	return new ResponseEntity<>(recipeDto, HttpStatus.INSUFFICIENT_STORAGE);
        }
    }
}
