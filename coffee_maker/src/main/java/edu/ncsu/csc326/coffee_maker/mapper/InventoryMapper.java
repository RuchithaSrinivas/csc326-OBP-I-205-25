package edu.ncsu.csc326.coffee_maker.mapper;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import edu.ncsu.csc326.coffee_maker.entity.Inventory;

/**
 * Converts between InventoryDto and Inventory entity.
 */
public class InventoryMapper {

	/**
	 * Default constructor
	 */
    public InventoryMapper() {
		super();
	}

	/**
     * Converts an Inventory entity to InventoryDto
     * @param inventory Inventory to convert
     * @return InventoryDto object
     */
    public static InventoryDto mapToInventoryDto(Inventory inventory) {
        // Convert the ingredients HashMap into a Map (key-value pair) representation for the DTO
        Map<String, Integer> ingredientMap = inventory.getIngredients()
                .entrySet()
                .stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        return new InventoryDto(inventory.getId(), ingredientMap);
    }

    /**
     * Converts an InventoryDto to an Inventory entity
     * @param inventoryDto InventoryDto to convert
     * @return Inventory entity
     */
    public static Inventory mapToInventory(InventoryDto inventoryDto) {
        // Directly use the Map from the DTO to populate the Inventory's ingredients HashMap
        HashMap<String, Integer> map = (HashMap<String, Integer>) inventoryDto.getIngredients();
        Long id = inventoryDto.getId();

        return new Inventory(id, map);
    }
}
