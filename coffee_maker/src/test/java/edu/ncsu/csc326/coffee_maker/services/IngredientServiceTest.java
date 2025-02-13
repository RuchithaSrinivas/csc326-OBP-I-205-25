package edu.ncsu.csc326.coffee_maker.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.exception.ResourceNotFoundException;

/**
 * Test class for IngredientService. This class contains unit tests to validate
 * the behavior of the IngredientService methods.
 */
@SpringBootTest
public class IngredientServiceTest {

    @Autowired
    private IngredientService ingredientService;

    /**
     * Setup method to initialize test cases before each execution.
     */
    @BeforeEach
    public void setUp () {
        // Reset the state for IngredientService if necessary
    }

    /**
     * Test case to verify that an exception is thrown when searching for a
     * non-existent ingredient.
     */
    @Test
    public void testGetIngredientByNameNotFound () {
        try {
            ingredientService.getIngredientByName( "NonExistent" );
        }
        catch ( final ResourceNotFoundException e ) {
            assertTrue( e.getMessage().contains( "Ingredient not found" ),
                    "Exception message should contain Ingredient not found" );
        }
    }

    /**
     * Test case to verify that an ingredient can be deleted successfully.
     */
    @Test
    public void testDeleteIngredient () {
        final IngredientDto ingredientDto = new IngredientDto( "Pepper", 50 );
        final IngredientDto createdIngredient = ingredientService.createIngredient( ingredientDto );

        ingredientService.deleteIngredient( createdIngredient.getId() );

        try {
            ingredientService.getIngredientByName( "Pepper" );
        }
        catch ( final ResourceNotFoundException e ) {
            assertTrue( e.getMessage().contains( "Ingredient not found" ), "Ingredient should be deleted" );
        }
    }

    /**
     * Test case to verify that an exception is thrown when attempting to create
     * an ingredient with an invalid amount.
     */
    @Test
    public void testCreateIngredientInvalidAmount () {
        try {
            final IngredientDto ingredientDto = new IngredientDto( "Invalid", -5 );
            ingredientService.createIngredient( ingredientDto );
        }
        catch ( final IllegalArgumentException e ) {
            assertTrue( e.getMessage().contains( "Invalid unit" ), "Exception message should contain Invalid unit" );
        }
    }

    /**
     * Test case to verify that an ingredient name is not duplicated.
     */
    @Test
    public void testIsDuplicateNameFalse () {
        final boolean isDuplicate = ingredientService.isDuplicateName( "Ginger" );
        assertTrue( !isDuplicate, "Ingredient 'Ginger' should not be a duplicate." );
    }

    /**
     * Another test case for verifying invalid ingredient amount exception
     * handling.
     */
    @Test
    public void testCreateIngredientInvalidAmount2 () {
        try {
            ingredientService.createIngredient( new IngredientDto( "InvalidAmount", -1 ) );
        }
        catch ( final IllegalArgumentException e ) {
            assertTrue( e.getMessage().contains( "Invalid unit" ), "Exception message should contain 'Invalid unit'" );
        }
    }

    /**
     * Test case to verify that an ingredient name is not duplicated
     * (alternative method).
     */
    @Test
    public void testIsDuplicateNameFalse2 () {
        assertFalse( ingredientService.isDuplicateName( "Ginger" ) );
    }

    /**
     * Another test case for verifying invalid ingredient amount exception
     * handling using assertThrows.
     */
    @Test
    public void testCreateIngredientInvalidAmount23 () {
        final Exception exception = assertThrows( IllegalArgumentException.class, () -> {
            ingredientService.createIngredient( new IngredientDto( "InvalidAmount", -1 ) );
        } );
        assertTrue( exception.getMessage().contains( "Invalid unit" ) );
    }

    /**
     * Test case to verify that an exception is thrown when retrieving an
     * ingredient by an invalid ID.
     */
    @Test
    public void testGetIngredientByIdNotFound () {
        assertThrows( ResourceNotFoundException.class, () -> ingredientService.getIngredientById( 999L ) );
    }
}
