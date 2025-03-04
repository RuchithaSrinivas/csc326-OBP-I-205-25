package edu.ncsu.csc326.coffee_maker.services.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.entity.Inventory;
import edu.ncsu.csc326.coffee_maker.entity.Recipe;
import edu.ncsu.csc326.coffee_maker.mapper.RecipeMapper;
import edu.ncsu.csc326.coffee_maker.repositories.InventoryRepository;
import edu.ncsu.csc326.coffee_maker.services.MakeRecipeService;
import jakarta.transaction.Transactional;

/**
 * Implementation of the MakeRecipeService interface.
 */
@Service
public class MakeRecipeServiceImpl implements MakeRecipeService {

    /**
     * Default constructor
     *
     * @param inventoryRepository
     *            - instance of InventoryRepository
     */
    public MakeRecipeServiceImpl ( final InventoryRepository inventoryRepository ) {
        super();
        this.inventoryRepository = inventoryRepository;
    }

    /** Connection to the repository to work with the DAO + database */
    @Autowired
    private final InventoryRepository inventoryRepository;

    /**
     * Removes the ingredients used to make the specified recipe. Assumes that
     * the user has checked that there are enough ingredients to make
     *
     * @param inventoryDto
     *            current inventory
     * @param recipeDto
     *            recipe to make
     * @return updated inventory
     */
    @Override
    @Transactional
    public boolean makeRecipe ( final InventoryDto inventoryDto, final RecipeDto recipeDto ) {
        final Inventory inventory = inventoryRepository.findById( inventoryDto.getId() ).orElse( null );
        if ( inventory == null ) {
            return false;
        }

        final Recipe recipe = RecipeMapper.mapToRecipe( recipeDto );

        if ( enoughIngredients( inventory, recipe ) ) {
            final Map<String, Integer> inventoryIngredients = new HashMap<>( inventory.getIngredients() );
            final List<Ingredient> recipeIngredients = recipe.getIngredients();

            for ( final Ingredient ingredient : recipeIngredients ) {
                final String ingredientName = ingredient.getName();
                final int requiredAmount = ingredient.getAmount();
                final int currentAmount = inventoryIngredients.get( ingredientName );
                final int newAmount = currentAmount - requiredAmount;
                inventoryIngredients.put( ingredientName, newAmount );

            }

            // Explicitly update the inventory object
            inventory.setIngredients( inventoryIngredients );
            inventoryRepository.save( inventory );

            return true;
        }

        return false;
    }

    /**
     * Returns true if there are enough ingredients to make the beverage.
     *
     * @param inventory
     *            coffee maker inventory
     * @param recipe
     *            recipe to check if there are enough ingredients
     * @return true if enough ingredients to make the beverage
     */
    private boolean enoughIngredients ( final Inventory inventory, final Recipe recipe ) {
        final Map<String, Integer> inventoryIngredients = inventory.getIngredients();
        final List<Ingredient> recipeIngredients = recipe.getIngredients();

        for ( final Ingredient ingredient : recipeIngredients ) {
            final String ingredientName = ingredient.getName();
            final int requiredAmount = ingredient.getAmount();
            if ( !inventoryIngredients.containsKey( ingredientName )
                    || inventoryIngredients.get( ingredientName ) < requiredAmount ) {
                return false;
            }
        }
        return true;
    }

}
