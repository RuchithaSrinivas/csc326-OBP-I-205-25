package edu.ncsu.csc326.coffee_maker.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.coffee_maker.TestUtils;
import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import jakarta.persistence.EntityManager;

@SpringBootTest
@AutoConfigureMockMvc
public class InventoryControllerTest {

    @Autowired
    private MockMvc       mvc;

    @Autowired
    private EntityManager entityManager;

    /**
     * Sets up the test case by clearing and reinitializing the inventory. Since
     * inventory is treated as a singleton (only one row), we must truncate for
     * auto increment on the id to work correctly.
     *
     * @throws Exception
     *             if error occurs during setup
     */
    @BeforeEach
    public void setUp () throws Exception {
        entityManager.createNativeQuery( "DELETE FROM recipes_ingredients" ).executeUpdate();
        entityManager.createNativeQuery( "DELETE FROM ingredients" ).executeUpdate();
        entityManager.createNativeQuery( "DELETE FROM inventory" ).executeUpdate();

        entityManager.createNativeQuery( "INSERT INTO inventory (id) VALUES (1)" ).executeUpdate();

        entityManager.createNativeQuery( "INSERT INTO ingredients (id, amount, name) VALUES (1, 0, 'Coffee')" )
                .executeUpdate();
        entityManager.createNativeQuery( "INSERT INTO ingredients (id, amount, name) VALUES (2, 0, 'Milk')" )
                .executeUpdate();
        entityManager.createNativeQuery( "INSERT INTO ingredients (id, amount, name) VALUES (3, 0, 'Sugar')" )
                .executeUpdate();
        entityManager.createNativeQuery( "INSERT INTO ingredients (id, amount, name) VALUES (4, 0, 'Chocolate')" )
                .executeUpdate();
        entityManager.flush();
    }

    /**
     * Test to ensure GET /api/inventory returns the current inventory state.
     *
     * @throws Exception
     *             if an error occurs during the test
     */
    @Test
    @Transactional
    public void testGetInventory () throws Exception {
        final String response = mvc.perform( get( "/api/inventory" ) ).andExpect( status().isOk() ).andReturn()
                .getResponse().getContentAsString();

        System.out.println( "Inventory Response: " + response );

        mvc.perform( get( "/api/inventory" ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$.ingredients" ).exists() ).andExpect( jsonPath( "$.ingredients" ).isMap() );
    }

    /**
     * Test to ensure PUT /api/inventory successfully updates inventory amounts.
     *
     * @throws Exception
     *             if an error occurs during the test
     */
    @Test
    @Transactional
    public void testUpdateInventory () throws Exception {
        final Map<String, Integer> updatedIngredients = new HashMap<>();
        updatedIngredients.put( "Coffee", 15 );
        updatedIngredients.put( "Milk", 20 );
        updatedIngredients.put( "Sugar", 35 );
        updatedIngredients.put( "Chocolate", 30 );

        final InventoryDto updatedInventory = new InventoryDto( 1L, updatedIngredients );

        mvc.perform( put( "/api/inventory" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedInventory ) ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$.ingredients.Coffee" ).value( 15 ) )
                .andExpect( jsonPath( "$.ingredients.Milk" ).value( 20 ) )
                .andExpect( jsonPath( "$.ingredients.Sugar" ).value( 35 ) )
                .andExpect( jsonPath( "$.ingredients.Chocolate" ).value( 30 ) );
    }

    /**
     * Cleans up database tables after each test to ensure a fresh state.
     * Deletes entries from `recipes_ingredients`, `inventory_ingredients`,
     * `ingredients`, and `inventory` tables, then flushes changes.
     */
    @AfterEach
    public void tearDown () {
        entityManager.createNativeQuery( "DELETE FROM recipes_ingredients" ).executeUpdate();
        entityManager.createNativeQuery( "DELETE FROM inventory_ingredients" ).executeUpdate(); // NEW
                                                                                                // LINE
        entityManager.createNativeQuery( "DELETE FROM ingredients" ).executeUpdate();
        entityManager.createNativeQuery( "DELETE FROM inventory" ).executeUpdate();
        entityManager.flush();
    }

}
