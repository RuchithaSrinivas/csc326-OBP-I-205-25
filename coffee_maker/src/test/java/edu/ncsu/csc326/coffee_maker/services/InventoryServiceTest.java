package edu.ncsu.csc326.coffee_maker.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import jakarta.persistence.EntityManager;

/**
 * Tests InventoryServiceImpl.
 */
@SpringBootTest
public class InventoryServiceTest {
	
	/** Reference to InventoryService (and InventoryServiceImpl). */
	@Autowired
	private InventoryService inventoryService;
	
	/** Reference to IngredientService (and IngredientServiceImpl). */
	@Autowired
    private IngredientService ingredientService;

	
	/** Reference to EntityManager */
	@Autowired
	private EntityManager entityManager;
	
	/**
	 * Sets up the test case.  We assume only one inventory row. Because inventory is
	 * treated as a singleton (only one row), we must truncate for 
	 * auto increment on the id to work correctly.
	 * @throws java.lang.Exception if error
	 */
	@BeforeEach
	public void setUp() throws Exception {
		entityManager.createNativeQuery("DELETE FROM recipes_ingredients").executeUpdate();
		entityManager.createNativeQuery("DELETE FROM ingredients").executeUpdate();
		entityManager.createNativeQuery("DELETE FROM inventory").executeUpdate();
		entityManager.createNativeQuery("ALTER TABLE inventory AUTO_INCREMENT = 1").executeUpdate();
		
		ingredientService.createIngredient(new IngredientDto("Coffee", 5));
        ingredientService.createIngredient(new IngredientDto("Milk", 5));
        ingredientService.createIngredient(new IngredientDto("Sugar", 5));
        ingredientService.createIngredient(new IngredientDto("Chocolate", 5));
	}
	
	/**
	 * Tests InventoryService.createInventory().
	 */
	@Test
	@Transactional
	public void testCreateInventory() {
		HashMap<String, Integer> ingredients = new HashMap<>();
        ingredients.put("Coffee", 5);
        ingredients.put("Milk", 9);
        ingredients.put("Sugar", 14);
        ingredients.put("Chocolate", 23);
        
        InventoryDto inventoryDto = new InventoryDto(1L, ingredients);
        InventoryDto createdInventoryDto = inventoryService.createInventory(inventoryDto);
        
        assertAll("InventoryDto contents",
                () -> assertEquals(1L, createdInventoryDto.getId()),
                () -> assertEquals(4, createdInventoryDto.getIngredients().size()),
                () -> assertEquals(5, createdInventoryDto.getIngredients().get("Coffee")),
                () -> assertEquals(9, createdInventoryDto.getIngredients().get("Milk")),
                () -> assertEquals(14, createdInventoryDto.getIngredients().get("Sugar")),
                () -> assertEquals(23, createdInventoryDto.getIngredients().get("Chocolate")));
	}
	
	/**
	 * Tests InventoryService.updateInventory()
	 */
	@Test
	@Transactional
	public void testUpdateInventory() {
		HashMap<String, Integer> initialIngredients = new HashMap<>();
        initialIngredients.put("Coffee", 5);
        initialIngredients.put("Milk", 5);
        initialIngredients.put("Sugar", 5);
        initialIngredients.put("Chocolate", 5);
        
        InventoryDto initialInventory = new InventoryDto(1L, initialIngredients);
        inventoryService.createInventory(initialInventory);
        
        InventoryDto inventoryDto = inventoryService.getInventory();
        HashMap<String, Integer> updatedIngredients = new HashMap<>();
        updatedIngredients.put("Coffee", 35);
        updatedIngredients.put("Milk", 17);
        updatedIngredients.put("Sugar", 12);
        updatedIngredients.put("Chocolate", 14);
        
        inventoryDto.setIngredients(updatedIngredients);
        InventoryDto updatedInventoryDto = inventoryService.updateInventory(inventoryDto);
        
        assertAll("InventoryDto contents",
                () -> assertEquals(1L, updatedInventoryDto.getId()),
                () -> assertEquals(4, updatedInventoryDto.getIngredients().size()),
		        () -> assertEquals(35, updatedInventoryDto.getIngredients().get("Coffee")),
		        () -> assertEquals(17, updatedInventoryDto.getIngredients().get("Milk")),
		        () -> assertEquals(12, updatedInventoryDto.getIngredients().get("Sugar")),
		        () -> assertEquals(14, updatedInventoryDto.getIngredients().get("Chocolate")));
	}
	
	/**
	 * Test for non-existent ingredient
	 */
	@Test
	@Transactional
    public void testUpdateInventoryWithNonexistentIngredient() {
        HashMap<String, Integer> ingredients = new HashMap<>();
        ingredients.put("NonexistentIngredient", 10);
        
        InventoryDto inventoryDto = new InventoryDto(1L, ingredients);
        
        assertThrows(IllegalArgumentException.class, () -> {
            inventoryService.updateInventory(inventoryDto);
        });
    }
	
	/**
	 * Test to verify sync
	 */
	@Test
    @Transactional
    public void testUpdateInventorySyncsWithIngredients() {
        HashMap<String, Integer> updatedIngredients = new HashMap<>();
        updatedIngredients.put("Coffee", 35);
        
        InventoryDto inventoryDto = new InventoryDto(1L, updatedIngredients);
        inventoryService.updateInventory(inventoryDto);
        
        IngredientDto coffeeIngredient = ingredientService.getIngredientByName("Coffee");
        assertEquals(35, coffeeIngredient.getAmount());
    }
}
