package edu.ncsu.csc326.coffee_maker.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.services.IngredientService;

/**
 * Unit tests for the IngredientController class.
 */
public class IngredientControllerTest {

    /**
     * Controller instance to be tested.
     */
    @InjectMocks
    private IngredientController ingredientController;

    /**
     * Mocked IngredientService to simulate service layer behavior.
     */
    @Mock
    private IngredientService    ingredientService;

    /**
     * Sample ingredient DTO for testing.
     */
    private IngredientDto        ingredientDto;

    /**
     * Sets up test data and initializes mocks before each test case.
     */
    @BeforeEach
    public void setUp () {
        MockitoAnnotations.openMocks( this );
        ingredientDto = new IngredientDto( "Sugar", 100 );
    }

    /**
     * Tests retrieval of an ingredient by its ID.
     */
    @Test
    public void testGetIngredientById () {
        when( ingredientService.getIngredientById( 1L ) ).thenReturn( ingredientDto );
        final ResponseEntity<IngredientDto> response = ingredientController.getIngredient( 1L );
        assertEquals( HttpStatus.OK, response.getStatusCode() );
        assertEquals( ingredientDto, response.getBody() );
    }

    /**
     * Tests retrieval of all ingredients.
     */
    @Test
    public void testGetAllIngredients () {
        final List<IngredientDto> ingredients = Arrays.asList( new IngredientDto( "Sugar", 100 ),
                new IngredientDto( "Salt", 50 ) );
        when( ingredientService.getAllIngredients() ).thenReturn( ingredients );
        final ResponseEntity<List<IngredientDto>> response = ingredientController.getAllIngredients();
        assertEquals( HttpStatus.OK, response.getStatusCode() );
        assertEquals( 2, response.getBody().size() );
    }

    /**
     * Tests the creation of a new ingredient.
     */
    @Test
    public void testCreateIngredient () {
        when( ingredientService.createIngredient( ingredientDto ) ).thenReturn( ingredientDto );
        final ResponseEntity<IngredientDto> response = ingredientController.createIngredient( ingredientDto );
        assertEquals( HttpStatus.OK, response.getStatusCode() );
        assertEquals( ingredientDto, response.getBody() );
    }

    /**
     * Tests the creation of an invalid ingredient and verifies exception
     * handling.
     */
    @Test
    public void testCreateIngredientInvalid () {
        final IngredientDto invalidDto = new IngredientDto( "", -1 ); // Invalid
                                                                      // ingredient
        when( ingredientService.createIngredient( invalidDto ) )
                .thenThrow( new IllegalArgumentException( "Invalid unit" ) );

        try {
            ingredientController.createIngredient( invalidDto );
        }
        catch ( final Exception e ) {
            assertEquals( "Invalid unit", e.getMessage() );
        }
    }

    /**
     * Tests the deletion of an ingredient by its ID.
     */
    @Test
    public void testDeleteIngredient () {
        doNothing().when( ingredientService ).deleteIngredient( 1L );
        final ResponseEntity<Void> response = ingredientController.deleteIngredient( 1L );
        assertEquals( HttpStatus.NO_CONTENT, response.getStatusCode() );
    }

    /**
     * Tests attempting to delete a non-existent ingredient and verifies
     * exception handling.
     */
    @Test
    public void testDeleteIngredientNotFound () {
        doThrow( new IllegalArgumentException( "Ingredient not found with ID" ) ).when( ingredientService )
                .deleteIngredient( 999L );

        try {
            ingredientController.deleteIngredient( 999L );
        }
        catch ( final Exception e ) {
            assertEquals( "Ingredient not found with ID", e.getMessage() );
        }
    }
}
