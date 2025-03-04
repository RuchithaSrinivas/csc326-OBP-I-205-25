
package edu.ncsu.csc326.coffee_maker.services.impl;


import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.entity.Inventory;
import edu.ncsu.csc326.coffee_maker.mapper.InventoryMapper;
import edu.ncsu.csc326.coffee_maker.repositories.IngredientRepository;
import edu.ncsu.csc326.coffee_maker.repositories.InventoryRepository;
import edu.ncsu.csc326.coffee_maker.services.InventoryService;
import jakarta.transaction.Transactional;

/**
 * Implementation of the InventoryService interface.
 */
@Service
public class InventoryServiceImpl implements InventoryService {
	
	/**
	 * Default constructor
	 * @param inventoryRepository - inventory repository
	 * @param ingredientRepository - ingredient repository
	 */
	public InventoryServiceImpl(InventoryRepository inventoryRepository, IngredientRepository ingredientRepository) {
		super();
		this.inventoryRepository = inventoryRepository;
		this.ingredientRepository = ingredientRepository;
	}

	/** Connection to the repository to work with the DAO + database */
	@Autowired
	private InventoryRepository inventoryRepository;
	
	/** Connection to the ingredient repository to work with the DAO + database */
	@Autowired
    private IngredientRepository ingredientRepository;

	/**
	 * Creates the inventory.
	 * @param inventoryDto inventory to create
	 * @return updated inventory after creation
	 */
	@Override
	public InventoryDto createInventory(InventoryDto inventoryDto) {
		validateInventory(inventoryDto);
        Inventory inventory = InventoryMapper.mapToInventory(inventoryDto);
        inventory = inventoryRepository.save(inventory);
        return InventoryMapper.mapToInventoryDto(inventory);
	}

	/**
	 * Returns the single inventory.
	 * @return the single inventory
	 */
	@Override
	public InventoryDto getInventory() {
		Inventory inventory = inventoryRepository.findAll()
	            .stream()
	            .findFirst()
	            .orElseGet(() -> {
	                Inventory newInventory = new Inventory();
	                newInventory.setIngredients(new HashMap<>());
	                return inventoryRepository.save(newInventory);
	            });
	        
	        return InventoryMapper.mapToInventoryDto(inventory);
	}

	/**
	 * Updates the contents of the inventory.
	 * @param inventoryDto values to update
	 * @return updated inventory
	 */
	@Override
	@Transactional
	public InventoryDto updateInventory(InventoryDto inventoryDto) {
		validateInventory(inventoryDto);
        
        Inventory currentInventory = inventoryRepository.findAll()
            .stream()
            .findFirst()
            .orElseGet(() -> new Inventory());
            
        for (Map.Entry<String, Integer> entry : inventoryDto.getIngredients().entrySet()) {
            String ingredientName = entry.getKey();
            Integer newAmount = entry.getValue();
            
            Ingredient ingredient = ingredientRepository
                .findByName(ingredientName)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Ingredient not found: " + ingredientName));
                    
            ingredient.setAmount(newAmount);
            ingredientRepository.save(ingredient);
            currentInventory.getIngredients().put(ingredientName, newAmount);
        }
        
        currentInventory = inventoryRepository.save(currentInventory);
        return InventoryMapper.mapToInventoryDto(currentInventory);
	}
	
	/**
	 * Validates an inventory DTO to ensure it and its ingredients meet required criteria.
	 * 
	 * @param inventoryDto the inventory DTO to validate
	 * @throws IllegalArgumentException if the inventory or its ingredients are null, or if any ingredient quantity is null or non-positive
	 */
	private void validateInventory(InventoryDto inventoryDto) {
		if (inventoryDto == null || inventoryDto.getIngredients() == null) {
            throw new IllegalArgumentException("Inventory and ingredients cannot be null");
        }

        for (Map.Entry<String, Integer> entry : inventoryDto.getIngredients().entrySet()) {
            validateIngredientExists(entry.getKey());
            if (entry.getValue() == null || entry.getValue() <= 0) {
                throw new IllegalArgumentException(
                    "Invalid quantity for ingredient " + entry.getKey() + ". Must be a positive integer.");
            }
        }
	}
	
	/**
	 * Validates that an ingredient with the given name exists in the system.
	 * 
	 * @param name the name of the ingredient to validate
	 * @throws IllegalArgumentException if no ingredient exists with the given name
	 */
	private void validateIngredientExists(String name) {
        if (!ingredientRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Ingredient does not exist: " + name);
        }
    }
}
