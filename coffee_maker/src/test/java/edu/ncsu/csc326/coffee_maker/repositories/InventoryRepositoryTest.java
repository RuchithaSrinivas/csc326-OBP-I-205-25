package edu.ncsu.csc326.coffee_maker.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import edu.ncsu.csc326.coffee_maker.entity.Inventory;
import jakarta.persistence.EntityManager;

/**
 * Tests InventoryRepository. Uses the real database - not an embedded one.
 */
@DataJpaTest
@AutoConfigureTestDatabase ( replace = Replace.NONE )
public class InventoryRepositoryTest {

    /** Reference to inventory repository */
    @Autowired
    private InventoryRepository inventoryRepository;

    /** Reference to EntityManager */
    @Autowired
    private TestEntityManager   testEntityManager;

    /** Reference to inventory */
    private Inventory           inventory;

    /**
     * Sets up the test case. We assume only one inventory row.
     *
     * @throws java.lang.Exception
     *             if error
     */
    @BeforeEach
    public void setUp () throws Exception {
        final EntityManager entityManager = testEntityManager.getEntityManager();
        entityManager.createNativeQuery( "DELETE FROM recipes_ingredients" ).executeUpdate();
        entityManager.createNativeQuery( "DELETE FROM ingredients" ).executeUpdate();
        entityManager.createNativeQuery( "DELETE FROM inventory" ).executeUpdate();

        final HashMap<String, Integer> ingredients = new HashMap<>();
        ingredients.put( "Coffee", 20 );
        ingredients.put( "Milk", 14 );
        ingredients.put( "Sugar", 32 );
        ingredients.put( "Chocolate", 10 );

        inventory = new Inventory( null, ingredients );
        inventoryRepository.save( inventory );
        testEntityManager.flush();
    }

    /**
     * Test saving the inventory and retrieving from the repository.
     */
    @Test
    public void testSaveAndGetInventory () {
        final HashMap<String, Integer> ingredients = new HashMap<>();
        ingredients.put( "Coffee", 20 );
        ingredients.put( "Milk", 14 );
        ingredients.put( "Sugar", 32 );
        ingredients.put( "Chocolate", 10 );

        final Inventory inventory = new Inventory( null, ingredients );
        inventoryRepository.save( inventory );
        testEntityManager.flush();

        final Inventory fetchedInventory = inventoryRepository.findById( inventory.getId() ).orElse( null );
        assertNotNull( fetchedInventory );
        assertEquals( ingredients, fetchedInventory.getIngredients() );
    }

    /**
     * Tests updating the inventory
     */
    @Test
    public void testUpdateInventory () {
        final Inventory fetchedInventory = inventoryRepository.findById( inventory.getId() ).orElse( null );
        assertNotNull( fetchedInventory );

        final HashMap<String, Integer> updatedIngredients = new HashMap<>();
        updatedIngredients.put( "Coffee", 13 );
        updatedIngredients.put( "Milk", 14 );
        updatedIngredients.put( "Sugar", 27 );
        updatedIngredients.put( "Chocolate", 23 );

        fetchedInventory.setIngredients( updatedIngredients );
        final Inventory updatedInventory = inventoryRepository.save( fetchedInventory );

        assertEquals( updatedIngredients, updatedInventory.getIngredients() );
    }

    /**
     * Tests saving and retrieving an {@link Inventory} entity.
     *
     * This test creates an {@link Inventory} with a set of ingredients, saves
     * it to the repository, and verifies that it can be fetched and matches the
     * original data.
     *
     */
    @Test
    public void testSimpleSaveAndGetInventory () {
        final HashMap<String, Integer> ingredients = new HashMap<>();
        ingredients.put( "Test Ingredient", 50 );

        final Inventory inventory = new Inventory( null, ingredients );
        inventoryRepository.save( inventory );
        testEntityManager.flush();

        final Inventory fetchedInventory = inventoryRepository.findById( inventory.getId() ).orElse( null );
        assertNotNull( fetchedInventory );
        assertEquals( ingredients, fetchedInventory.getIngredients() );
    }

}
