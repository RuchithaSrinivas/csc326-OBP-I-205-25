/**
 *
 */
package edu.ncsu.csc326.coffee_maker.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.repositories.InventoryRepository;
import edu.ncsu.csc326.coffee_maker.repositories.RecipeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

/**
 *
 */
@SpringBootTest
public class MakeRecipeServiceTest {

    @Autowired
    private MakeRecipeService   makeRecipeService;

    @Autowired
    private RecipeService       recipeService;

    @Autowired
    private RecipeRepository    recipeRepository;

    @Autowired
    private InventoryService    inventoryService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private EntityManager       entityManager;

    /**
     * Sets up the test case.
     *
     * @throws java.lang.Exception
     */
    @BeforeEach
    public void setUp () throws Exception {
        recipeRepository.deleteAll();
        inventoryRepository.deleteAll();
        final Query query = entityManager.createNativeQuery( "DELETE FROM inventory" );
        query.executeUpdate();
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.MakeRecipeService#makeRecipe(edu.ncsu.csc326.coffee_maker.dto.InventoryDto, edu.ncsu.csc326.coffee_maker.dto.RecipeDto)}.
     */
    @Test
    @Transactional
    public void testMakeRecipe () {
        // Create Recipe with Ingredients
        final List<Ingredient> coffeeIngredients = new ArrayList<>();
        coffeeIngredients.add( new Ingredient( 1L, "Coffee", 9 ) );
        coffeeIngredients.add( new Ingredient( 2L, "Milk", 1 ) );
        coffeeIngredients.add( new Ingredient( 3L, "Vanilla", 1 ) );

        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, coffeeIngredients );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        // Create Inventory with Ingredients
        final Map<String, Integer> inventoryIngredients = new HashMap<>();
        inventoryIngredients.put( "Coffee", 10 );
        inventoryIngredients.put( "Milk", 10 );
        inventoryIngredients.put( "Vanilla", 10 );
        inventoryIngredients.put( "Chocolate", 10 );

        final InventoryDto inventoryDto = new InventoryDto( 1L, inventoryIngredients );
        final InventoryDto savedInventoryDto = inventoryService.createInventory( inventoryDto );

        makeRecipeService.makeRecipe( savedInventoryDto, savedRecipe );
        final InventoryDto retrievedInventoryDto = inventoryService.getInventory();

        // Check updated inventory after making recipe
        assertAll( "InventoryDto contents",
                () -> assertEquals( 1, retrievedInventoryDto.getIngredients().get( "Coffee" ) ),
                () -> assertEquals( 9, retrievedInventoryDto.getIngredients().get( "Milk" ) ),
                () -> assertEquals( 9, retrievedInventoryDto.getIngredients().get( "Vanilla" ) ),
                () -> assertEquals( 10, retrievedInventoryDto.getIngredients().get( "Chocolate" ) ) );

        // Create another Recipe that requires more Coffee than available
        final List<Ingredient> latteIngredients = new ArrayList<>();
        latteIngredients.add( new Ingredient( 1L, "Coffee", 2 ) );
        latteIngredients.add( new Ingredient( 2L, "Milk", 1 ) );
        latteIngredients.add( new Ingredient( 3L, "Vanilla", 1 ) );

        final RecipeDto recipe2 = new RecipeDto( 1L, "Latte", 30, latteIngredients );

        // Should return false because coffee is not enough in inventory
        assertFalse( makeRecipeService.makeRecipe( retrievedInventoryDto, recipe2 ) );

        // Inventory should remain unchanged
        assertAll( "InventoryDto contents",
                () -> assertEquals( 1, retrievedInventoryDto.getIngredients().get( "Coffee" ) ),
                () -> assertEquals( 9, retrievedInventoryDto.getIngredients().get( "Milk" ) ),
                () -> assertEquals( 9, retrievedInventoryDto.getIngredients().get( "Vanilla" ) ),
                () -> assertEquals( 10, retrievedInventoryDto.getIngredients().get( "Chocolate" ) ) );
    }

}
