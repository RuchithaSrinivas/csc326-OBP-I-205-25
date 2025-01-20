package edu.ncsu.csc326.coffee_maker.controllers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.ncsu.csc326.coffee_maker.TestUtils;
import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.entity.Recipe;
import edu.ncsu.csc326.coffee_maker.mapper.RecipeMapper;
import edu.ncsu.csc326.coffee_maker.repositories.RecipeRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class RecipeControllerTest {
	/** Mock MVC for testing controller */
	@Autowired
	private MockMvc mvc;

	/** Reference to recipe repository */
	@Autowired
	private RecipeRepository recipeRepository;

	/**
	 * Sets up the test case.
	 * 
	 * @throws java.lang.Exception if error
	 */
	@BeforeEach
	public void setUp () throws Exception {
		recipeRepository.deleteAll();
	}

	
	/**
     * Test to ensure GET /api/recipes returns an empty list when no recipes exist.
     * 
     * @throws Exception if an error occurs during the test
     */
    @Test
    @Transactional
    public void testGetRecipes() throws Exception {
        String recipe = mvc.perform(get("/api/recipes"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertFalse(recipe.contains("Mocha"));
    }

    /**
     * Test to ensure POST /api/recipes successfully creates a recipe.
     * 
     * @throws Exception if an error occurs during the test
     */
    @Test
    @Transactional
    public void testCreateRecipe() throws Exception {
        RecipeDto recipeDto = new RecipeDto(0L, "Mocha", 200, 2, 1, 1, 3);

        mvc.perform(post("/api/recipes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtils.asJsonString(recipeDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mocha"))
                .andExpect(jsonPath("$.price").value("200"))
                .andExpect(jsonPath("$.coffee").value("2"))
                .andExpect(jsonPath("$.milk").value("1"))
                .andExpect(jsonPath("$.sugar").value("1"))
                .andExpect(jsonPath("$.chocolate").value("3"));
    }

    /**
     * Test to ensure GET /api/recipes/{name} returns the correct recipe when it exists.
     * 
     * @throws Exception if an error occurs during the test
     */
    @Test
    @Transactional
    public void testGetRecipeByName() throws Exception {
        RecipeDto recipeDto = new RecipeDto(0L, "Latte", 150, 2, 2, 1, 0);
        Recipe recipe = RecipeMapper.mapToRecipe(recipeDto);
        recipe = recipeRepository.save(recipe);

        mvc.perform(get("/api/recipes/Latte")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Latte"))
                .andExpect(jsonPath("$.price").value("150"));
    }

    /**
     * Test to ensure DELETE /api/recipes/{id} successfully deletes a recipe.
     * 
     * @throws Exception if an error occurs during the test
     */
    @Test
    @Transactional
    public void testDeleteRecipe() throws Exception {
        RecipeDto recipeDto = new RecipeDto(0l, "Espresso", 100, 2, 0, 0, 0);
        Recipe recipe = RecipeMapper.mapToRecipe(recipeDto);
        recipe = recipeRepository.save(recipe);
        
        MvcResult response = mvc.perform(get("/api/recipes/Espresso")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Espresso"))
                .andExpect(jsonPath("$.price").value("100"))
                .andReturn();
        
		String jsonResponse = response.getResponse().getContentAsString();
		ObjectMapper objectMapper = new ObjectMapper();
		RecipeDto newRecipeDto = objectMapper.readValue(jsonResponse, RecipeDto.class);
        Long recipeId = newRecipeDto.getId();

        mvc.perform(delete("/api/recipes/" + recipeId))
                .andExpect(status().isOk())
                .andExpect(content().string("Recipe deleted successfully."));
    }

    /**
     * Test to ensure POST /api/recipes returns CONFLICT status for duplicate recipe names.
     * 
     * @throws Exception if an error occurs during the test
     */
    @Test
    @Transactional
    public void testCreateDuplicateRecipe() throws Exception {
        RecipeDto recipeDto = new RecipeDto(0L, "Cappuccino", 250, 3, 1, 1, 1);
        Recipe recipe = RecipeMapper.mapToRecipe(recipeDto);
        recipe = recipeRepository.save(recipe);

        mvc.perform(post("/api/recipes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtils.asJsonString(recipeDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict());
    }

    /**
     * Test to ensure POST /api/recipes returns INSUFFICIENT_STORAGE when the limit of 3 recipes is reached.
     * 
     * @throws Exception if an error occurs during the test
     */
    @Test
    @Transactional
    public void testCreateRecipeLimitExceeded() throws Exception {
    	recipeRepository.save(RecipeMapper.mapToRecipe(new RecipeDto(0L, "Recipe1", 100, 1, 1, 1, 1)));
        recipeRepository.save(RecipeMapper.mapToRecipe(new RecipeDto(0L, "Recipe2", 200, 2, 2, 2, 2)));
        recipeRepository.save(RecipeMapper.mapToRecipe(new RecipeDto(0L, "Recipe3", 300, 3, 3, 3, 3)));

        RecipeDto recipeDto = new RecipeDto(0L, "Recipe4", 400, 4, 4, 4, 4);

        mvc.perform(post("/api/recipes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtils.asJsonString(recipeDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInsufficientStorage());
    }
}
