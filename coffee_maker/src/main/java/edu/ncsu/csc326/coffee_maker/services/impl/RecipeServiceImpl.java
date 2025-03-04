package edu.ncsu.csc326.coffee_maker.services.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.entity.Recipe;
import edu.ncsu.csc326.coffee_maker.exception.ResourceNotFoundException;
import edu.ncsu.csc326.coffee_maker.mapper.IngredientMapper;
import edu.ncsu.csc326.coffee_maker.mapper.RecipeMapper;
import edu.ncsu.csc326.coffee_maker.repositories.RecipeRepository;
import edu.ncsu.csc326.coffee_maker.services.RecipeService;

/**
 * Implementation of the RecipeService interface.
 */
@Service
public class RecipeServiceImpl implements RecipeService {

	/**
	 * Default constructor
	 * @param recipeRepository - the recipe repository
	 */
	public RecipeServiceImpl(RecipeRepository recipeRepository) {
		super();
		this.recipeRepository = recipeRepository;
	}

	/** Connection to the repository to work with the DAO + database */
	@Autowired
	private RecipeRepository recipeRepository;

	/**
	 * Creates a recipe with the given information.
	 * @param recipeDto recipe to create
	 * @return created recipe
	 */
	@Override
	public RecipeDto createRecipe(RecipeDto recipeDto) {
		if (recipeRepository.count() >= 3) {
            throw new IllegalStateException("Too Many: Cannot add more than 3 recipes.");
        }
		
		int price = recipeDto.getPrice();
		String name = recipeDto.getName();
		List<Ingredient> ingredients = recipeDto.getIngredients();
		
        if (price <= 0) {
            throw new IllegalArgumentException("Invalid Price: Price must be a positive integer.");
        }

//        if (recipeRepository.findByName(name) == null) {
//            throw new IllegalArgumentException("Duplicate: Recipe name already exists.");
//        }

        if (ingredients.isEmpty()) {
            throw new IllegalArgumentException("No Ingredients: Recipe must have at least one ingredient.");
        }

        for (Ingredient ingredient : ingredients) {
            if (ingredient.getAmount() <= 0) {
                throw new IllegalArgumentException("Invalid Unit: Ingredient units must be positive.");
            }
        }
        
        Recipe recipe = RecipeMapper.mapToRecipe(recipeDto);
        Recipe savedRecipe = recipeRepository.save(recipe);

        return RecipeMapper.mapToRecipeDto(savedRecipe);
	}
	
	/**
	 * Returns the recipe with the given id.
	 * @param recipeId recipe's id
	 * @return the recipe with the given id
	 * @throws ResourceNotFoundException if the recipe doesn't exist
	 */
	@Override
	public RecipeDto getRecipeById(Long recipeId) {
		Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(
				() -> new ResourceNotFoundException("Recipe does not exist with id " + recipeId)
		);
		return RecipeMapper.mapToRecipeDto(recipe);
	}
	
	/**
	 * Returns the recipe with the given name
	 * @param recipeName recipe's name
	 * @return the recipe with the given name.
	 * @throws ResourceNotFoundException if the recipe doesn't exist
	 */
	@Override
	public RecipeDto getRecipeByName(String recipeName) {
		Recipe recipe = recipeRepository.findByName(recipeName).orElseThrow(
				() -> new ResourceNotFoundException("Recipe does not exist with name " + recipeName)
		);
		return RecipeMapper.mapToRecipeDto(recipe);		
	}
	
	/**
	 * Returns true if the recipe already exists in the database.
	 * @param recipeName recipe's name to check
	 * @return true if already in the database
	 */
	@Override
	public boolean isDuplicateName(String recipeName) {
		try {
			getRecipeByName(recipeName);
			return true;
		} catch (ResourceNotFoundException e) {
			return false;
		}
	}

	/**
	 * Returns a list of all the recipes
	 * @return all the recipes
	 */
	@Override
	public List<RecipeDto> getAllRecipes() {
		List<Recipe> recipes = recipeRepository.findAll();
		return recipes.stream().map((recipe) -> RecipeMapper.mapToRecipeDto(recipe)).collect(Collectors.toList());
	}

	/**
	 * Updates the recipe with the given id with the recipe information
	 * @param recipeId id of recipe to update
	 * @param recipeDto values to update
	 * @return updated recipe
	 * @throws ResourceNotFoundException if the recipe doesn't exist
	 */
	@Override
	public RecipeDto updateRecipe(Long recipeId, RecipeDto recipeDto) {
		Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(
				() -> new ResourceNotFoundException("Recipe does not exist with id " + recipeId)
		);
		
		recipe.setName(recipeDto.getName());
		recipe.setPrice(recipeDto.getPrice());
		recipe.updateIngredients(recipeDto.getIngredients());
		
		Recipe savedRecipe = recipeRepository.save(recipe);
		
		return RecipeMapper.mapToRecipeDto(savedRecipe);
	}

	/**
	 * Deletes the recipe with the given id
	 * @param recipeId recipe's id
	 * @throws ResourceNotFoundException if the recipe doesn't exist
	 */
	@Override
	public void deleteRecipe(Long recipeId) {
		Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(
				() -> new ResourceNotFoundException("Recipe does not exist with id " + recipeId)
		);
		
		recipeRepository.delete(recipe);
	}
	
	/**
	 * Adds new ingredients to the specified recipe.
	 * 
	 * @param recipeId id of the recipe to which ingredients should be added.
	 * @param newIngredients list of ingredients to add.
	 * @return updated recipe DTO with the new ingredients.
	 * @throws ResourceNotFoundException if the recipe does not exist.
	 * @throws IllegalArgumentException if more than 2 ingredients are added or if an ingredient has an invalid unit.
	 */
	public RecipeDto addIngredientsToRecipe(Long recipeId, List<IngredientDto> newIngredients) {
		Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(
				() -> new ResourceNotFoundException("Recipe does not exist with id " + recipeId)
		);

        if (newIngredients.size() > 2) {
            throw new IllegalArgumentException("Cannot add more than 2 ingredients at a time.");
        }

        for (IngredientDto newIngredient : newIngredients) {
            if (newIngredient.getAmount() <= 0) {
                throw new IllegalArgumentException("Invalid Unit: Ingredient units must be positive.");
            }

            boolean exists = recipe.getIngredients().stream()
                .anyMatch(ri -> ri.getId().equals(newIngredient.getId()));

            if (!exists) {
                recipe.getIngredients().add(IngredientMapper.mapToIngredient(newIngredient));
            }
        }

        return RecipeMapper.mapToRecipeDto(recipe);
    }

	/**
	 * Deletes an ingredient from the specified recipe.
	 * 
	 * @param recipeId id of the recipe from which the ingredient should be removed.
	 * @param ingredientId idd of the ingredient to be deleted.
	 * @throws ResourceNotFoundException if the recipe does not exist.
	 */
    public void deleteIngredient(Long recipeId, Long ingredientId) {
    	Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(
				() -> new ResourceNotFoundException("Recipe does not exist with id " + recipeId)
		);

        recipe.getIngredients().removeIf(ri -> ri.getId().equals(ingredientId));

        recipeRepository.save(recipe); 
    }

    /**
	 * Updates the quantity of an ingredient in a recipe.
	 * 
	 * @param recipeId id of the recipe in which the ingredient quantity should be updated.
	 * @param ingredientId id of the ingredient whose quantity needs to be updated.
	 * @param newQuantity updated quantity of the ingredient.
	 * @return updated recipe DTO with the modified ingredient quantity.
	 * @throws ResourceNotFoundException if the recipe does not exist.
	 * @throws IllegalArgumentException if the new quantity is not a positive integer.
	 */
    public RecipeDto updateIngredientQuantity(Long recipeId, Long ingredientId, int newQuantity) {
    	Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(
				() -> new ResourceNotFoundException("Recipe does not exist with id " + recipeId)
		);

        if (newQuantity <= 0) {
            throw new IllegalArgumentException("Invalid Unit: Quantity must be positive.");
        }

        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.getId().equals(ingredientId)) {
            	ingredient.setAmount(newQuantity);
                break;
            }
        }
        recipe = recipeRepository.save(recipe);

        return RecipeMapper.mapToRecipeDto(recipe);
    }
}
