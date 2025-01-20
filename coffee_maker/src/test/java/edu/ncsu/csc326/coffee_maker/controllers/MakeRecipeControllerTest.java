/**
 *
 */
package edu.ncsu.csc326.coffee_maker.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.entity.Inventory;
import edu.ncsu.csc326.coffee_maker.entity.Recipe;
import edu.ncsu.csc326.coffee_maker.mapper.InventoryMapper;
import edu.ncsu.csc326.coffee_maker.mapper.RecipeMapper;
import edu.ncsu.csc326.coffee_maker.repositories.InventoryRepository;
import edu.ncsu.csc326.coffee_maker.repositories.RecipeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

/**
 *
 */
@SpringBootTest
@AutoConfigureMockMvc
class MakeRecipeControllerTest {

    /** Mock MVC for testing controller */
    @Autowired
    private MockMvc             mvc;

    @Autowired
    private RecipeRepository    recipeRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    // @Autowired
    // private RecipeService recipeService;

    @Autowired
    private EntityManager       entityManager;

    // @Autowired
    // private MakeRecipeService makeRecipeService;

    /**
     * @throws java.lang.Exception
     */
    @BeforeEach
    void setUp () throws Exception {
        recipeRepository.deleteAll();
        final Query query = entityManager.createNativeQuery( "TRUNCATE TABLE inventory" );
        query.executeUpdate();
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.controllers.MakeRecipeController#makeRecipe(java.lang.String, java.lang.Integer)}.
     */
    @Test
    @Transactional
    void testMakeRecipe () throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200, 2, 1, 1, 3 );
        Recipe recipe = RecipeMapper.mapToRecipe( recipeDto );
        recipe = recipeRepository.save( recipe );

        final InventoryDto inventoryDto = new InventoryDto( 1L, 4, 10, 15, 20 );
        Inventory inventory = InventoryMapper.mapToInventory( inventoryDto );
        inventory = inventoryRepository.save( inventory );

        final int amountPaidMore = 250;

        // test when amount paid is less than price of recipe
        mvc.perform( post( "/api/makerecipe/Mocha" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( amountPaidMore ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$" ).value( 50 ) );

        // test when amount paid is equal to price of recipe
        mvc.perform( post( "/api/makerecipe/Mocha" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto.getPrice() ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$" ).value( 0 ) );

        final int amountPaidLess = 50;

        // test when amount paid is less than price of recipe
        mvc.perform( post( "/api/makerecipe/Mocha" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( amountPaidLess ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isConflict() ).andExpect( jsonPath( "$" ).value( 50 ) );

        // test when not enough inventory
        mvc.perform( post( "/api/makerecipe/Mocha" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto.getPrice() ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() ).andExpect( jsonPath( "$" ).value( 200 ) );
    }

}
