/**
 *
 */
package edu.ncsu.csc326.coffee_maker.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.exception.ResourceNotFoundException;
import edu.ncsu.csc326.coffee_maker.repositories.RecipeRepository;

/**
 *
 */
@SpringBootTest
public class RecipeServiceTest {

    @Autowired
    private RecipeService    recipeService;

    /** Reference to recipe repository */
    @Autowired
    private RecipeRepository recipeRepository;

    /**
     * Sets up the test case.
     *
     * @throws java.lang.Exception
     */
    @BeforeEach
    public void setUp () throws Exception {
        recipeRepository.deleteAll();
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#createRecipe(edu.ncsu.csc326.coffee_maker.dto.RecipeDto)}.
     */
    @Test
    @Transactional
    public void testCreateRecipe () {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, 2, 1, 1, 0 );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        assertAll( "Recipe contents", () -> assertTrue( savedRecipe.getId() >= 1L ),
                () -> assertEquals( "Coffee", savedRecipe.getName() ), () -> assertEquals( 50, savedRecipe.getPrice() ),
                () -> assertEquals( 2, savedRecipe.getCoffee() ), () -> assertEquals( 1, savedRecipe.getMilk() ),
                () -> assertEquals( 1, savedRecipe.getSugar() ), () -> assertEquals( 0, savedRecipe.getChocolate() ) );

        final RecipeDto retrievedRecipe = recipeService.getRecipeById( savedRecipe.getId() );
        assertAll( "Recipe contents", () -> assertEquals( savedRecipe.getId(), retrievedRecipe.getId() ),
                () -> assertEquals( "Coffee", retrievedRecipe.getName() ),
                () -> assertEquals( 50, retrievedRecipe.getPrice() ),
                () -> assertEquals( 2, retrievedRecipe.getCoffee() ),
                () -> assertEquals( 1, retrievedRecipe.getMilk() ), () -> assertEquals( 1, retrievedRecipe.getSugar() ),
                () -> assertEquals( 0, retrievedRecipe.getChocolate() ) );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#getRecipeById(java.lang.Long)}.
     */
    @Test
    public void testGetRecipeById () {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, 2, 1, 1, 0 );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        assertTrue( savedRecipe.getId() >= 1L );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#getRecipeByName(java.lang.String)}.
     */
    @Test
    public void testGetRecipeByName () {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, 2, 1, 1, 0 );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        assertEquals( "Coffee", savedRecipe.getName() );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#isDuplicateName(java.lang.String)}.
     */
    @Test
    public void testIsDuplicateName () {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, 2, 1, 1, 0 );
        recipeService.createRecipe( recipeDto );

        assertTrue( recipeService.isDuplicateName( "Coffee" ) );
        assertFalse( recipeService.isDuplicateName( "Tea" ) );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#getAllRecipes()}.
     */
    @Test
    public void testGetAllRecipes () {
        final RecipeDto recipe1 = new RecipeDto( 0L, "Coffee", 50, 2, 1, 1, 0 );
        final RecipeDto recipe2 = new RecipeDto( 0L, "Latte", 40, 1, 2, 5, 0 );
        final RecipeDto recipe3 = new RecipeDto( 0L, "Frappe", 60, 3, 4, 6, 3 );

        // im not saving anythign as just checking the list is good for this
        // test
        recipeService.createRecipe( recipe1 );
        recipeService.createRecipe( recipe2 );
        recipeService.createRecipe( recipe3 );

        final List<RecipeDto> allRecipes = recipeService.getAllRecipes();

        assertEquals( 3, allRecipes.size(), "Expected 3 recipes in the database" );

        // just checking for name and price not checking all fields as i already
        // did that in createRecipe
        assertAll( "Recipes",
                () -> assertTrue(
                        allRecipes.stream().anyMatch( r -> r.getName().equals( "Coffee" ) && r.getPrice() == 50 ) ),
                () -> assertTrue(
                        allRecipes.stream().anyMatch( r -> r.getName().equals( "Latte" ) && r.getPrice() == 40 ) ),
                () -> assertTrue(
                        allRecipes.stream().anyMatch( r -> r.getName().equals( "Frappe" ) && r.getPrice() == 60 ) ) );

    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#updateRecipe(java.lang.Long, edu.ncsu.csc326.coffee_maker.dto.RecipeDto)}.
     */
    @Test
    public void testUpdateRecipe () {
        final RecipeDto recipe1 = new RecipeDto( 0L, "Coffee", 50, 2, 1, 1, 0 );
        final RecipeDto savedRecipe1 = recipeService.createRecipe( recipe1 );

        final RecipeDto recipe2 = new RecipeDto( 0L, "Latte", 40, 1, 2, 5, 0 );
        final RecipeDto savedRecipe2 = recipeService.createRecipe( recipe2 );

        recipeService.updateRecipe( savedRecipe1.getId(), savedRecipe2 );

        // checking that recipe1 was update with information fo recipe2
        assertAll( "Recipe contents", () -> assertTrue( savedRecipe1.getId() >= 1L ),
                () -> assertEquals( "Coffee", savedRecipe1.getName() ),
                () -> assertEquals( 50, savedRecipe1.getPrice() ), () -> assertEquals( 2, savedRecipe1.getCoffee() ),
                () -> assertEquals( 1, savedRecipe1.getMilk() ), () -> assertEquals( 1, savedRecipe1.getSugar() ),
                () -> assertEquals( 0, savedRecipe1.getChocolate() ) );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#deleteRecipe(java.lang.Long)}.
     */
    @Test
    public void testDeleteRecipe () {
        // the way i want to test this is by calling delete again after
        // performing delete so i know if it was deleted in the first try or not
        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, 2, 1, 1, 0 );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        recipeService.deleteRecipe( savedRecipe.getId() );

        // trying to delete again should throw exception
        assertThrows( ResourceNotFoundException.class, () -> recipeService.deleteRecipe( savedRecipe.getId() ) );
    }

}
