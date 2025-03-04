package edu.ncsu.csc326.coffee_maker.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.services.IngredientService;

/**
 * Ingredient Controller class
 */
@CrossOrigin ( "*" )
@RestController
@RequestMapping ( "/api/ingredients" )
public class IngredientController {

	/**
	 * Default constructor
	 * @param ingredientService instance of IngredientService
	 */
    public IngredientController(IngredientService ingredientService) {
		super();
		this.ingredientService = ingredientService;
	}

	@Autowired
    private IngredientService ingredientService;

    /**
     * Fetches a specific {@link Ingredient} by its ID.
     *
     * @param id
     *            the ID of the ingredient to fetch
     * @return a {@link ResponseEntity} containing the {@link IngredientDto}
     *         with status OK
     */
    @GetMapping ( "{id}" )
    public ResponseEntity<IngredientDto> getIngredient ( @PathVariable ( "id" ) final Long id ) {
        final IngredientDto ingredientDto = ingredientService.getIngredientById( id );
        return ResponseEntity.ok( ingredientDto );
    }

    /**
     * Fetches all {@link Ingredient}s.
     *
     * @return a {@link ResponseEntity} containing a list of
     *         {@link IngredientDto}s with status OK
     */
    @GetMapping
    public ResponseEntity<List<IngredientDto>> getAllIngredients () {
        final List<IngredientDto> ingredients = ingredientService.getAllIngredients();
        return ResponseEntity.ok( ingredients );
    }

    /**
     * Creates a new {@link Ingredient}.
     *
     * @param ingredientDto
     *            the {@link IngredientDto} containing the ingredient details
     * @return a {@link ResponseEntity} containing the created
     *         {@link IngredientDto} with status OK
     */
    @PostMapping
    public ResponseEntity<IngredientDto> createIngredient ( @RequestBody final IngredientDto ingredientDto ) {
        final IngredientDto savedIngredientDto = ingredientService.createIngredient( ingredientDto );
        return ResponseEntity.ok( savedIngredientDto );
    }

    /**
     * Deletes a specific {@link Ingredient} by its ID.
     *
     * @param id
     *            the ID of the ingredient to delete
     * @return a {@link ResponseEntity} with no content and status NO_CONTENT
     */
    @DeleteMapping ( "{id}" )
    public ResponseEntity<Void> deleteIngredient ( @PathVariable ( "id" ) final Long id ) {
        ingredientService.deleteIngredient( id );
        return ResponseEntity.noContent().build();
    }
}
