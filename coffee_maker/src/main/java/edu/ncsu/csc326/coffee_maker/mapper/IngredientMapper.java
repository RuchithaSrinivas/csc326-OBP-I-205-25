package edu.ncsu.csc326.coffee_maker.mapper;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;

/**
 * Mapper class for converting between {@link Ingredient} and
 * {@link IngredientDto}.
 *
 * <p>
 * This class provides static methods to map between the entity and DTO objects,
 * which is useful for transferring data between the layers of the application.
 * </p>
 */
public class IngredientMapper {

	/**
	 * Default constructor
	 */
    public IngredientMapper() {
		super();
	}

	/**
     * Converts an {@link Ingredient} entity to an {@link IngredientDto}.
     *
     * @param ingredient
     *            the {@link Ingredient} entity to be mapped
     * @return a new {@link IngredientDto} containing the ingredient's data
     */
    public static IngredientDto mapToIngredientDto ( final Ingredient ingredient ) {
        final IngredientDto ingredientDto = new IngredientDto();
        ingredientDto.setName( ingredient.getName() );
        ingredientDto.setId( ingredient.getId() );
        ingredientDto.setAmount( ingredient.getAmount() );
        return ingredientDto;
    }

    /**
     * Converts an {@link IngredientDto} to an {@link Ingredient} entity.
     *
     * @param ingredientDto
     *            the {@link IngredientDto} to be mapped
     * @return a new {@link Ingredient} entity containing the DTO's data
     */
    public static Ingredient mapToIngredient ( final IngredientDto ingredientDto ) {
        final Ingredient ingredient = new Ingredient();
        ingredient.setName( ingredientDto.getName() );
        ingredient.setId( ingredientDto.getId() );
        ingredient.setAmount( ingredientDto.getAmount() );
        return ingredient;
    }

}