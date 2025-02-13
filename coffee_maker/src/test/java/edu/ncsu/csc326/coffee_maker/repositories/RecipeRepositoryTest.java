/**
 *
 */
package edu.ncsu.csc326.coffee_maker.repositories;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.entity.Recipe;

/**
 * Tests Recipe repository
 */
@DataJpaTest
@AutoConfigureTestDatabase ( replace = Replace.NONE )
class RecipeRepositoryTest {


    /** Reference to recipe repository */
    @Autowired
    private RecipeRepository recipeRepository;
    
    List<Ingredient> ingredients1 = List.of(new Ingredient(3L, "Sugar", 2), new Ingredient(4L, "Chocolate", 2));        
    List<Ingredient> ingredients2 = List.of(new Ingredient(5L, "Espresso", 3), new Ingredient(6L, "Vanilla", 3));

    /**
     * Sets up the test case.
     *
     * @throws java.lang.Exception
     *             if error
     */
    @BeforeEach
    public void setUp () throws Exception {
        recipeRepository.deleteAll();
        
        final Recipe recipe1 = new Recipe( 1L, "Coffee", 50, ingredients1 );
        final Recipe recipe2 = new Recipe( 2L, "Latte", 100, ingredients2 );

        recipeRepository.save( recipe1 );
        recipeRepository.save( recipe2 );
    }

    /**
     * Tests the findByName function. Checks for recipe name, price, and ingredient's name and quantity in created recipe 1
     */
    @Test
    public void testGetRecipeByName () {
        final Optional<Recipe> recipe = recipeRepository.findByName( "Coffee" );
        
        final Recipe actualRecipe = recipe.get();
        assertAll( "Recipe contents", () -> assertEquals( "Coffee", actualRecipe.getName() ),
                () -> assertEquals( 50, actualRecipe.getPrice() ), 
                () -> assertEquals(2, actualRecipe.getIngredients().size()),
                () -> assertEquals("Sugar", actualRecipe.getIngredients().get(0).getName()),
                () -> assertEquals(2, actualRecipe.getIngredients().get(0).getAmount()),
                () -> assertEquals("Chocolate", actualRecipe.getIngredients().get(1).getName()),
                () -> assertEquals(2, actualRecipe.getIngredients().get(1).getAmount()) );
    }

    /**
     * Tests the findByName function. Checks for recipe name, price, and ingredient's name and quantity in created recipe 2
     */
    @Test
    public void testGetRecipeByNameLatte () {
        final Optional<Recipe> recipe = recipeRepository.findByName( "Latte" );
        final Recipe actualRecipe = recipe.get();
        assertAll( "Recipe contents", () -> assertEquals( "Latte", actualRecipe.getName() ),
                () -> assertEquals( 100, actualRecipe.getPrice() ), 
                () -> assertEquals(2, actualRecipe.getIngredients().size()),
                () -> assertEquals("Espresso", actualRecipe.getIngredients().get(0).getName()),
                () -> assertEquals(3, actualRecipe.getIngredients().get(0).getAmount()),
                () -> assertEquals("Vanilla", actualRecipe.getIngredients().get(1).getName()),
                () -> assertEquals(3, actualRecipe.getIngredients().get(1).getAmount()) );
    }

    /**
     * Tests the findByName function for invalid situation when non-existing recipe name is given
     */
    @Test
    public void testGetRecipeByNameInvalid () {
        final Optional<Recipe> recipe = recipeRepository.findByName( "Unknown" );
        assertTrue( recipe.isEmpty() );
    }

}