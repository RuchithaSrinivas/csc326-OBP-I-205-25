/**
 *
 */
package edu.ncsu.csc326.coffee_maker.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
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
    	List<Ingredient> ingredients = List.of(new Ingredient(5L, "Espresso", 3), new Ingredient(6L, "Vanilla", 3));
    	
        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, ingredients );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        assertAll( "Recipe contents", () -> assertTrue( savedRecipe.getId() >= 1L ),
                () -> assertEquals( "Coffee", savedRecipe.getName() ), () -> assertEquals( 50, savedRecipe.getPrice() ),
                () -> assertEquals(2, savedRecipe.getIngredients().size()),
                () -> assertEquals("Espresso", savedRecipe.getIngredients().get(0).getName()),
                () -> assertEquals(3, savedRecipe.getIngredients().get(0).getAmount()),
                () -> assertEquals("Vanilla", savedRecipe.getIngredients().get(1).getName()),
                () -> assertEquals(3, savedRecipe.getIngredients().get(1).getAmount()) );

        final RecipeDto retrievedRecipe = recipeService.getRecipeById( savedRecipe.getId() );
        assertAll( "Recipe contents", () -> assertEquals( savedRecipe.getId(), retrievedRecipe.getId() ),
                () -> assertEquals( "Coffee", retrievedRecipe.getName() ),
                () -> assertEquals( 50, retrievedRecipe.getPrice() ),
                () -> assertEquals(2, savedRecipe.getIngredients().size()),
                () -> assertEquals("Espresso", savedRecipe.getIngredients().get(0).getName()),
                () -> assertEquals(3, savedRecipe.getIngredients().get(0).getAmount()),
                () -> assertEquals("Vanilla", savedRecipe.getIngredients().get(1).getName()),
                () -> assertEquals(3, savedRecipe.getIngredients().get(1).getAmount()) );
        
        List<Ingredient> invalidEmpty = new ArrayList<>();;
        final RecipeDto recipeDto1 = new RecipeDto( 0L, "Latte", 150, invalidEmpty );
        assertThrows(IllegalArgumentException.class,
                ()->{
                	recipeService.createRecipe( recipeDto1 );
                });

    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#getRecipeById(java.lang.Long)}.
     */
    @Test
    public void testGetRecipeById () {
    	List<Ingredient> ingredients = List.of(new Ingredient(5L, "Espresso", 3), new Ingredient(6L, "Vanilla", 3));

        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, ingredients );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        assertTrue( savedRecipe.getId() >= 1L );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#getRecipeByName(java.lang.String)}.
     */
    @Test
    public void testGetRecipeByName () {
    	List<Ingredient> ingredients = List.of(new Ingredient(5L, "Espresso", 3), new Ingredient(6L, "Vanilla", 3));

        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, ingredients );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        assertEquals( "Coffee", savedRecipe.getName() );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#isDuplicateName(java.lang.String)}.
     */
    @Test
    public void testIsDuplicateName () {
    	List<Ingredient> ingredients = List.of(new Ingredient(5L, "Espresso", 3), new Ingredient(6L, "Vanilla", 3));

        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, ingredients );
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
    	List<Ingredient> ingredients1 = List.of(new Ingredient(1L, "Coffee", 1), new Ingredient(2L, "Milk", 1));
        List<Ingredient> ingredients2 = List.of(new Ingredient(3L, "Sugar", 2), new Ingredient(4L, "Chocolate", 2));
        List<Ingredient> ingredients3 = List.of(new Ingredient(5L, "Espresso", 3), new Ingredient(6L, "Vanilla", 3));
        
        final RecipeDto recipe1 = new RecipeDto( 0L, "Coffee", 50, ingredients1 );
        final RecipeDto recipe2 = new RecipeDto( 0L, "Latte", 40, ingredients2 );
        final RecipeDto recipe3 = new RecipeDto( 0L, "Frappe", 60, ingredients3 );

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
    	List<Ingredient> ingredients1 = List.of(new Ingredient(1L, "Coffee", 1), new Ingredient(2L, "Milk", 1));
        List<Ingredient> ingredients2 = List.of(new Ingredient(3L, "Sugar", 2), new Ingredient(4L, "Chocolate", 2));
        
        final RecipeDto recipe1 = new RecipeDto( 0L, "Coffee", 50, ingredients1 );
        final RecipeDto savedRecipe1 = recipeService.createRecipe( recipe1 );

        final RecipeDto recipe2 = new RecipeDto( 0L, "Latte", 40, ingredients2 );
//        final RecipeDto savedRecipe2 = recipeService.createRecipe( recipe2 );

        RecipeDto updatedRecipe = recipeService.updateRecipe( savedRecipe1.getId(), recipe2 );

        // checking that recipe1 was update with information fo recipe2
        assertAll( "Recipe contents", () -> assertTrue( updatedRecipe.getId() >= 1L ),
                () -> assertEquals( "Latte", updatedRecipe.getName() ),
                () -> assertEquals( 40, updatedRecipe.getPrice() ),
                () -> assertEquals(2, updatedRecipe.getIngredients().size()),
                () -> assertEquals("Sugar", updatedRecipe.getIngredients().get(0).getName()),
                () -> assertEquals(2, updatedRecipe.getIngredients().get(0).getAmount()),
                () -> assertEquals("Chocolate", updatedRecipe.getIngredients().get(1).getName()),
                () -> assertEquals(2, updatedRecipe.getIngredients().get(1).getAmount()) );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#deleteRecipe(java.lang.Long)}.
     */
    @Test
    public void testDeleteRecipe () {
        List<Ingredient> ingredients = List.of(new Ingredient(5L, "Espresso", 3), new Ingredient(6L, "Vanilla", 3));

        // the way i want to test this is by calling delete again after
        // performing delete so i know if it was deleted in the first try or not
        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50, ingredients );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );

        recipeService.deleteRecipe( savedRecipe.getId() );

        // trying to delete again should throw exception
        assertThrows( ResourceNotFoundException.class, () -> recipeService.deleteRecipe( savedRecipe.getId() ) );
    }

}