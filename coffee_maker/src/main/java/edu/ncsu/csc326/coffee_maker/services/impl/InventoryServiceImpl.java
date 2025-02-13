
package edu.ncsu.csc326.coffee_maker.services.impl;


import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import edu.ncsu.csc326.coffee_maker.entity.Inventory;
import edu.ncsu.csc326.coffee_maker.mapper.InventoryMapper;
import edu.ncsu.csc326.coffee_maker.repositories.InventoryRepository;
import edu.ncsu.csc326.coffee_maker.services.InventoryService;

/**
 * Implementation of the InventoryService interface.
 */
@Service
public class InventoryServiceImpl implements InventoryService {
	
	/** Connection to the repository to work with the DAO + database */
	@Autowired
	private InventoryRepository inventoryRepository;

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
	public InventoryDto updateInventory(InventoryDto inventoryDto) {
        validateInventory(inventoryDto);
        
        Inventory currentInventory = inventoryRepository.findAll()
            .stream()
            .findFirst()
            .orElseGet(() -> new Inventory());
        
        Map<String, Integer> updatedIngredients = new HashMap<>(currentInventory.getIngredients());
        
        for (Map.Entry<String, Integer> entry : inventoryDto.getIngredients().entrySet()) {
            String ingredient = entry.getKey();
            Integer addAmount = entry.getValue();

            updatedIngredients.put(ingredient, addAmount);
        }
        
        currentInventory.setIngredients(updatedIngredients);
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
			if (entry.getValue() == null || entry.getValue() <= 0) {
				throw new IllegalArgumentException(
						"Invalid quantity for ingredient " + entry.getKey() + ". Must be a positive integer.");
			}
		}
	}
}
