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

    /** Connection to the repository to work with the DAO + database */
    @Autowired
    private RecipeRepository recipeRepository;

    /**
     * Creates a recipe with the given information.
     *
     * @param recipeDto
     *            recipe to create
     * @return created recipe
     */
    @Override
    public RecipeDto createRecipe ( final RecipeDto recipeDto ) {
        if ( recipeRepository.count() >= 3 ) {
            throw new IllegalStateException( "Too Many: Cannot add more than 3 recipes." );
        }

        final int price = recipeDto.getPrice();
        final String name = recipeDto.getName();
        final List<Ingredient> ingredients = recipeDto.getIngredients();

        if ( price <= 0 ) {
            throw new IllegalArgumentException( "Invalid Price: Price must be a positive integer." );
        }

        // if (recipeRepository.findByName(name) == null) {
        // throw new IllegalArgumentException("Duplicate: Recipe name already
        // exists.");
        // }

        if ( ingredients.isEmpty() ) {
            throw new IllegalArgumentException( "No Ingredients: Recipe must have at least one ingredient." );
        }

        for ( final Ingredient ingredient : ingredients ) {
            if ( ingredient.getAmount() <= 0 ) {
                throw new IllegalArgumentException( "Invalid Unit: Ingredient units must be positive." );
            }
        }

        final Recipe recipe = RecipeMapper.mapToRecipe( recipeDto );
        final Recipe savedRecipe = recipeRepository.save( recipe );

        return RecipeMapper.mapToRecipeDto( savedRecipe );
    }

    /**
     * Returns the recipe with the given id.
     *
     * @param recipeId
     *            recipe's id
     * @return the recipe with the given id
     * @throws ResourceNotFoundException
     *             if the recipe doesn't exist
     */
    @Override
    public RecipeDto getRecipeById ( final Long recipeId ) {
        final Recipe recipe = recipeRepository.findById( recipeId )
                .orElseThrow( () -> new ResourceNotFoundException( "Recipe does not exist with id " + recipeId ) );
        return RecipeMapper.mapToRecipeDto( recipe );
    }

    /**
     * Returns the recipe with the given name
     *
     * @param recipeName
     *            recipe's name
     * @return the recipe with the given name.
     * @throws ResourceNotFoundException
     *             if the recipe doesn't exist
     */
    @Override
    public RecipeDto getRecipeByName ( final String recipeName ) {
        final Recipe recipe = recipeRepository.findByName( recipeName )
                .orElseThrow( () -> new ResourceNotFoundException( "Recipe does not exist with name " + recipeName ) );
        return RecipeMapper.mapToRecipeDto( recipe );
    }

    /**
     * Returns true if the recipe already exists in the database.
     *
     * @param recipeName
     *            recipe's name to check
     * @return true if already in the database
     */
    @Override
    public boolean isDuplicateName ( final String recipeName ) {
        try {
            getRecipeByName( recipeName );
            return true;
        }
        catch ( final ResourceNotFoundException e ) {
            return false;
        }
    }

    /**
     * Returns a list of all the recipes
     *
     * @return all the recipes
     */
    @Override
    public List<RecipeDto> getAllRecipes () {
        final List<Recipe> recipes = recipeRepository.findAll();
        return recipes.stream().map( ( recipe ) -> RecipeMapper.mapToRecipeDto( recipe ) )
                .collect( Collectors.toList() );
    }

    // TODO UC 4
    /**
     * Updates the recipe with the given id with the recipe information
     *
     * @param recipeId
     *            id of recipe to update
     * @param recipeDto
     *            values to update
     * @return updated recipe
     * @throws ResourceNotFoundException
     *             if the recipe doesn't exist
     */
    @Override
    public RecipeDto updateRecipe ( final Long recipeId, final RecipeDto recipeDto ) {
        final Recipe recipe = recipeRepository.findById( recipeId )
                .orElseThrow( () -> new ResourceNotFoundException( "Recipe does not exist with id " + recipeId ) );

        recipe.setName( recipeDto.getName() );
        recipe.setPrice( recipeDto.getPrice() );
        recipe.updateIngredients( recipeDto.getIngredients() );

        final Recipe savedRecipe = recipeRepository.save( recipe );

        return RecipeMapper.mapToRecipeDto( savedRecipe );
    }

    /**
     * Deletes the recipe with the given id
     *
     * @param recipeId
     *            recipe's id
     * @throws ResourceNotFoundException
     *             if the recipe doesn't exist
     */
    @Override
    public void deleteRecipe ( final Long recipeId ) {
        final Recipe recipe = recipeRepository.findById( recipeId )
                .orElseThrow( () -> new ResourceNotFoundException( "Recipe does not exist with id " + recipeId ) );

        recipeRepository.delete( recipe );
    }

    /**
     * Adds new ingredients to the specified recipe.
     * 
     * @param recipeId
     *            id of the recipe to which ingredients should be added.
     * @param newIngredients
     *            list of ingredients to add.
     * @return updated recipe DTO with the new ingredients.
     * @throws ResourceNotFoundException
     *             if the recipe does not exist.
     * @throws IllegalArgumentException
     *             if more than 2 ingredients are added or if an ingredient has
     *             an invalid unit.
     */
    @Override
    public RecipeDto addIngredientsToRecipe ( final Long recipeId, final List<IngredientDto> newIngredients ) {
        final Recipe recipe = recipeRepository.findById( recipeId )
                .orElseThrow( () -> new ResourceNotFoundException( "Recipe does not exist with id " + recipeId ) );

        if ( newIngredients.size() > 2 ) {
            throw new IllegalArgumentException( "Cannot add more than 2 ingredients at a time." );
        }

        for ( final IngredientDto newIngredient : newIngredients ) {
            if ( newIngredient.getAmount() <= 0 ) {
                throw new IllegalArgumentException( "Invalid Unit: Ingredient units must be positive." );
            }

            final boolean exists = recipe.getIngredients().stream()
                    .anyMatch( ri -> ri.getId().equals( newIngredient.getId() ) );

            if ( !exists ) {
                recipe.getIngredients().add( IngredientMapper.mapToIngredient( newIngredient ) );
            }
        }

        return RecipeMapper.mapToRecipeDto( recipe );
    }

    /**
     * Deletes an ingredient from the specified recipe.
     * 
     * @param recipeId
     *            id of the recipe from which the ingredient should be removed.
     * @param ingredientId
     *            idd of the ingredient to be deleted.
     * @throws ResourceNotFoundException
     *             if the recipe does not exist.
     */
    @Override
    public void deleteIngredient ( final Long recipeId, final Long ingredientId ) {
        final Recipe recipe = recipeRepository.findById( recipeId )
                .orElseThrow( () -> new ResourceNotFoundException( "Recipe does not exist with id " + recipeId ) );

        recipe.getIngredients().removeIf( ri -> ri.getId().equals( ingredientId ) );

        recipeRepository.save( recipe );
    }

    /**
     * Updates the quantity of an ingredient in a recipe.
     * 
     * @param recipeId
     *            id of the recipe in which the ingredient quantity should be
     *            updated.
     * @param ingredientId
     *            id of the ingredient whose quantity needs to be updated.
     * @param newQuantity
     *            updated quantity of the ingredient.
     * @return updated recipe DTO with the modified ingredient quantity.
     * @throws ResourceNotFoundException
     *             if the recipe does not exist.
     * @throws IllegalArgumentException
     *             if the new quantity is not a positive integer.
     */
    @Override
    public RecipeDto updateIngredientQuantity ( final Long recipeId, final Long ingredientId, final int newQuantity ) {
        Recipe recipe = recipeRepository.findById( recipeId )
                .orElseThrow( () -> new ResourceNotFoundException( "Recipe does not exist with id " + recipeId ) );

        if ( newQuantity <= 0 ) {
            throw new IllegalArgumentException( "Invalid Unit: Quantity must be positive." );
        }

        for ( final Ingredient ingredient : recipe.getIngredients() ) {
            if ( ingredient.getId().equals( ingredientId ) ) {
                ingredient.setAmount( newQuantity );
                break;
            }
        }
        recipe = recipeRepository.save( recipe );

        return RecipeMapper.mapToRecipeDto( recipe );
    }
}
