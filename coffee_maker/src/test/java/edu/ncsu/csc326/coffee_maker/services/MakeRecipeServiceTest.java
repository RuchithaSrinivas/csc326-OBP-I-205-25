/**
 *
 */
package edu.ncsu.csc326.coffee_maker.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.repositories.RecipeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

/**
 *
 */
@SpringBootTest
public class MakeRecipeServiceTest {

    @Autowired
    private MakeRecipeService makeRecipeService;

    @Autowired
    private RecipeService     recipeService;

    @Autowired
    private RecipeRepository  recipeRepository;

    @Autowired
    private InventoryService  inventoryService;

    @Autowired
    private EntityManager     entityManager;

    /**
     * Sets up the test case.
     *
     * @throws java.lang.Exception
     */
    @BeforeEach
    public void setUp () throws Exception {
        recipeRepository.deleteAll();
        final Query query = entityManager.createNativeQuery( "TRUNCATE TABLE inventory" );
        query.executeUpdate();
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.MakeRecipeService#makeRecipe(edu.ncsu.csc326.coffee_maker.dto.InventoryDto, edu.ncsu.csc326.coffee_maker.dto.RecipeDto)}.
     */
    @Test
    @Transactional
    public void testMakeRecipe () {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, 9, 1, 1, 0 );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        final InventoryDto inventoryDto = new InventoryDto( 1L, 10, 10, 10, 10 );
        final InventoryDto createdInventoryDto = inventoryService.createInventory( inventoryDto );

        // should return true when there are enough ingredients in inventory
        assertTrue( makeRecipeService.makeRecipe( createdInventoryDto, savedRecipe ) );

        final InventoryDto retrivedInventoryDto = inventoryService.getInventory();

        // make recipe should delete given amount of ingredients in the recipe
        // from inventory
        assertAll( "InventoryDto contents", () -> assertEquals( 1L, retrivedInventoryDto.getId() ),
                () -> assertEquals( 1, retrivedInventoryDto.getCoffee() ),
                () -> assertEquals( 9, retrivedInventoryDto.getMilk() ),
                () -> assertEquals( 9, retrivedInventoryDto.getSugar() ),
                () -> assertEquals( 10, retrivedInventoryDto.getChocolate() ) );

        final RecipeDto recipe2 = new RecipeDto( 1L, "Latte", 30, 2, 1, 1, 0 );

        // should return false because coffee is not enough in inventory
        assertFalse( makeRecipeService.makeRecipe( retrivedInventoryDto, recipe2 ) );

        // should not change anyting in inventory because recipe was not made
        assertAll( "InventoryDto contents", () -> assertEquals( 1L, retrivedInventoryDto.getId() ),
                () -> assertEquals( 1, retrivedInventoryDto.getCoffee() ),
                () -> assertEquals( 9, retrivedInventoryDto.getMilk() ),
                () -> assertEquals( 9, retrivedInventoryDto.getSugar() ),
                () -> assertEquals( 10, retrivedInventoryDto.getChocolate() ) );
    }

}
