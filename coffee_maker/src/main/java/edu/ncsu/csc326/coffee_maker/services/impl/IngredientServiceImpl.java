package edu.ncsu.csc326.coffee_maker.services.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.entity.Inventory;
import edu.ncsu.csc326.coffee_maker.exception.ResourceNotFoundException;
import edu.ncsu.csc326.coffee_maker.mapper.IngredientMapper;
import edu.ncsu.csc326.coffee_maker.repositories.IngredientRepository;
import edu.ncsu.csc326.coffee_maker.repositories.InventoryRepository;
import edu.ncsu.csc326.coffee_maker.services.IngredientService;

/**
 * Service implementation for managing {@link Ingredient} entities.
 *
 * <p>
 * This class provides business logic for handling ingredients, including
 * creating, retrieving, updating, and deleting ingredients. It also includes
 * checks for duplicates and invalid data.
 * </p>
 */
@Service
public class IngredientServiceImpl implements IngredientService {

	/**
	 * Default constructor
	 * @param ingredientRepository - the ingredient repository
	 * @param inventoryRepository - the inventory repository
	 */
    public IngredientServiceImpl(IngredientRepository ingredientRepository, InventoryRepository inventoryRepository) {
		super();
		this.ingredientRepository = ingredientRepository;
		this.inventoryRepository = inventoryRepository;
	}

	@Autowired
    private IngredientRepository ingredientRepository;
    
    @Autowired
    private InventoryRepository inventoryRepository;

    /**
     * Creates a new ingredient.
     *
     * @param ingredientDto
     *            the {@link IngredientDto} containing the ingredient data
     * @return the created {@link IngredientDto}
     * @throws IllegalArgumentException
     *             if the ingredient quantity is non-positive or if the
     *             ingredient name is a duplicate
     */
    @Override
    public IngredientDto createIngredient ( final IngredientDto ingredientDto ) {
        if ( ingredientDto.getAmount() <= 0 ) {
            throw new IllegalArgumentException( "Invalid unit: Quantity must be a positive integer." );
        }

        if ( ingredientRepository.findByName( ingredientDto.getName() ).isPresent() ) {
            throw new IllegalArgumentException( "Duplicate ingredient: " + ingredientDto.getName() );
        }

        Ingredient ingredient = new Ingredient( null, ingredientDto.getName(), ingredientDto.getAmount() );
        ingredient = ingredientRepository.save( ingredient );
        
        Inventory inventory = inventoryRepository.findAll()
                .stream()
                .findFirst()
                .orElseGet(() -> new Inventory());

		inventory.addIngredient(ingredientDto.getAmount(), ingredientDto.getName());
		inventoryRepository.save(inventory);

        return IngredientMapper.mapToIngredientDto( ingredient );
    }

    /**
     * Retrieves an ingredient by its name.
     *
     * @param name
     *            the name of the ingredient to retrieve
     * @return the {@link IngredientDto} corresponding to the given name
     * @throws ResourceNotFoundException
     *             if no ingredient is found with the given name
     */
    @Override
    public IngredientDto getIngredientByName ( final String name ) {
        return ingredientRepository.findByName( name ).map( IngredientMapper::mapToIngredientDto )
                .orElseThrow( () -> new ResourceNotFoundException( "Ingredient not found: " + name ) );
    }

    /**
     * Checks if an ingredient with the given name already exists.
     *
     * @param ingredientName
     *            the name of the ingredient to check
     * @return true if an ingredient with the given name exists, otherwise false
     */
    @Override
    public boolean isDuplicateName ( final String ingredientName ) {
        return ingredientRepository.findByName( ingredientName ).isPresent();
    }

    /**
     * Deletes an ingredient by its ID.
     *
     * @param ingredientId
     *            the ID of the ingredient to delete
     * @throws IllegalArgumentException
     *             if no ingredient is found with the given ID
     */
    @Override
    public void deleteIngredient ( final Long ingredientId ) {
		Ingredient ingredient = ingredientRepository.findById(ingredientId)
				.orElseThrow(() -> new IllegalArgumentException("Ingredient not found with ID: " + ingredientId));

		Inventory inventory = inventoryRepository.findAll().stream().findFirst()
				.orElseThrow(() -> new IllegalStateException("No inventory found"));

		inventory.getIngredients().remove(ingredient.getName());
		inventoryRepository.save(inventory);

		ingredientRepository.deleteById(ingredientId);
    }

    /**
     * Deletes all ingredients.
     */
    @Override
    public void deleteAllIngredients () {
        ingredientRepository.deleteAll();
    }

    /**
     * Retrieves a list of all ingredients.
     *
     * @return a list of all {@link IngredientDto}s
     */
    @Override
    public List<IngredientDto> getAllIngredients () {
        return ingredientRepository.findAll().stream().map( IngredientMapper::mapToIngredientDto )
                .collect( Collectors.toList() );
    }

    /**
     * Retrieves an ingredient by its ID.
     *
     * @param ingredientId
     *            the ID of the ingredient to retrieve
     * @return the {@link IngredientDto} corresponding to the given ID
     * @throws ResourceNotFoundException
     *             if no ingredient is found with the given ID
     */
    @Override
    public IngredientDto getIngredientById ( final Long ingredientId ) {
        final Ingredient ingredient = ingredientRepository.findById( ingredientId ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with id " + ingredientId ) );
        return IngredientMapper.mapToIngredientDto( ingredient );
    }

    /**
     * Adds an ingredient by calling the
     * {@link #createIngredient(IngredientDto)} method.
     *
     * @param ingredientDto
     *            the {@link IngredientDto} to add
     * @return the created {@link IngredientDto}
     */
    @Override
    public IngredientDto addIngredient ( final IngredientDto ingredientDto ) {
        return createIngredient( ingredientDto );
    }

}
