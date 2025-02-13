package edu.ncsu.csc326.coffee_maker.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.ArrayList;
import java.util.List;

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
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.entity.Recipe;
import edu.ncsu.csc326.coffee_maker.mapper.RecipeMapper;
import edu.ncsu.csc326.coffee_maker.repositories.IngredientRepository;
import edu.ncsu.csc326.coffee_maker.repositories.RecipeRepository;
import edu.ncsu.csc326.coffee_maker.services.RecipeService;

@SpringBootTest
@AutoConfigureMockMvc
public class RecipeControllerTest {
	/** Mock MVC for testing controller */
	@Autowired
	private MockMvc mvc;

	/** Reference to recipe repository */
	@Autowired
	private RecipeRepository recipeRepository;
	
	@Autowired
	private RecipeService recipeService;
	
	@Autowired
	private IngredientRepository ingredientRepository;

	/**
	 * Sets up the test case.
	 * 
	 * @throws java.lang.Exception if error
	 */
	@BeforeEach
	public void setUp () throws Exception {
		recipeRepository.deleteAll();
		System.out.println("Recipe count after deleteAll(): " + recipeRepository.count());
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
    	List<Ingredient> ingredients = List.of(new Ingredient(1L, "Coffee", 1), new Ingredient(2L, "Milk", 1));
        RecipeDto recipeDto = new RecipeDto(0L, "Mocha", 200, ingredients);

        mvc.perform(post("/api/recipes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtils.asJsonString(recipeDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mocha"))
                .andExpect(jsonPath("$.price").value("200"))
                .andExpect(jsonPath("$.ingredients.length()").value(2)) // Ensuring 2 ingredients exist
                .andExpect(jsonPath("$.ingredients[?(@.name=='Coffee')].amount").value(1))
                .andExpect(jsonPath("$.ingredients[?(@.name=='Milk')].amount").value(1));
    }

    /**
     * Test to ensure GET /api/recipes/{name} returns the correct recipe when it exists.
     * 
     * @throws Exception if an error occurs during the test
     */
    @Test
    @Transactional
    public void testGetRecipeByName() throws Exception {
    	List<Ingredient> ingredients = List.of(new Ingredient(null, "Espresso", 3), new Ingredient(null, "Vanilla", 3));
    	RecipeDto recipeDto = new RecipeDto(0L, "Latte", 150, ingredients);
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
    	List<Ingredient> ingredients = List.of(new Ingredient(null, "Espresso", 3), new Ingredient(null, "Vanilla", 3));
    	RecipeDto recipeDto = new RecipeDto(0L, "Latte", 150, ingredients);
    	Recipe recipe = RecipeMapper.mapToRecipe(recipeDto);
        recipe = recipeRepository.save(recipe);
        
        MvcResult response = mvc.perform(get("/api/recipes/Latte")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Latte"))
                .andExpect(jsonPath("$.price").value("150"))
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
    	List<Ingredient> ingredients = List.of(new Ingredient(5L, "Espresso", 3), new Ingredient(6L, "Vanilla", 3));
    	RecipeDto recipeDto = new RecipeDto(0L, "Latte", 150, ingredients);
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
    	List<Ingredient> ingredients1 = List.of(new Ingredient(1L, "Coffee", 1), new Ingredient(2L, "Milk", 1));
        RecipeDto recipeDto1 = new RecipeDto(0L, "Latte", 150, ingredients1);
    	Recipe recipe1 = RecipeMapper.mapToRecipe(recipeDto1);
        recipe1 = recipeRepository.save(recipe1);

        List<Ingredient> ingredients2 = List.of(new Ingredient(3L, "Sugar", 2), new Ingredient(4L, "Chocolate", 2));
        RecipeDto recipeDto2 = new RecipeDto(0L, "Latte", 150, ingredients2);
    	Recipe recipe2 = RecipeMapper.mapToRecipe(recipeDto2);
        recipe2 = recipeRepository.save(recipe2);


        List<Ingredient> ingredients3 = List.of(new Ingredient(5L, "Espresso", 3), new Ingredient(6L, "Vanilla", 3));
        RecipeDto recipeDto3 = new RecipeDto(0L, "Latte", 150, ingredients3);
    	Recipe recipe3 = RecipeMapper.mapToRecipe(recipeDto3);
        recipe3 = recipeRepository.save(recipe3);

        RecipeDto recipeDto = new RecipeDto(0L, "Recipe4", 400, ingredients3);

        mvc.perform(post("/api/recipes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtils.asJsonString(recipeDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInsufficientStorage());
    }
    
    /**
     * Test to ensure POST /api/recipes/{recipeId}/add-ingredients returns INSUFFICIENT_STORAGE when more that 2 ingredients are being added.
     * 
     * @throws Exception
     */
    @Test
    @Transactional
    public void testAddIngredientsTooManyIngredients() throws Exception {
        List<Ingredient> ingredients1 = List.of(new Ingredient(1L, "Coffee", 1), new Ingredient(2L, "Milk", 1));
        RecipeDto recipeDto1 = new RecipeDto(0L, "Latte", 150, ingredients1);

        RecipeDto savedRecipeDto1 = recipeService.createRecipe(recipeDto1);

        // Add too many ingredients (more than 2)
        List<Ingredient> newIngredients = List.of(
                new Ingredient(3L, "Sugar", 1),
                new Ingredient(4L, "Chocolate", 1),
                new Ingredient(5L, "Vanilla", 1)
        );

        mvc.perform(post("/api/recipes/" + savedRecipeDto1.getId() + "/add-ingredients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtils.asJsonString(newIngredients))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInsufficientStorage());
    }
    
    /**
     * Test to ensure POST /api/recipes/{recipeId}/add-ingredients works as intended
     * @throws Exception
     */
    @Test
    @Transactional
    public void testAddIngredients() throws Exception {
        // Setup an existing recipe
        List<Ingredient> ingredients1 = List.of(new Ingredient(1L, "Coffee", 1), new Ingredient(2L, "Milk", 1));
        RecipeDto recipeDto1 = new RecipeDto(0L, "Latte", 150, ingredients1);

        RecipeDto savedRecipeDto1 = recipeService.createRecipe(recipeDto1);

        // Prepare new ingredients to be added
        List<Ingredient> newIngredients = List.of(new Ingredient(3L, "Sugar", 1), new Ingredient(4L, "Chocolate", 1));

        // Perform the add ingredients request
        mvc.perform(post("/api/recipes/" + savedRecipeDto1.getId() + "/add-ingredients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtils.asJsonString(newIngredients))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredients").isArray())
                .andExpect(jsonPath("$.ingredients.length()").value(4))
                .andExpect(jsonPath("$.ingredients[0].name").value("Coffee"))
                .andExpect(jsonPath("$.ingredients[1].name").value("Milk"))
                .andExpect(jsonPath("$.ingredients[2].name").value("Sugar"))
                .andExpect(jsonPath("$.ingredients[3].name").value("Chocolate"));
        
        Ingredient invalidNegative = new Ingredient(5L, "Coffee", -1);
        List<Ingredient> ingredients = List.of(invalidNegative);
        
        mvc.perform(post("/api/recipes/" + savedRecipeDto1.getId() + "/add-ingredients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtils.asJsonString(ingredients))
                .accept(MediaType.APPLICATION_JSON))
        		.andExpect(status().isInsufficientStorage());
        
    }
    
    /**
     * Test to ensure POST /api/recipes/{recipeId}/delete-ingredient/{ingredientId} works as intended
     * 
     * @throws Exception
     */
    @Test
    @Transactional
    public void testDeleteIngredient() throws Exception {
        // Create a recipe with ingredients
        Ingredient ingredient1 = new Ingredient(1L, "Coffee", 1);
        Ingredient ingredient2 = new Ingredient(2L, "Milk", 1);
        List<Ingredient> ingredients = List.of(ingredient1, ingredient2);
        
        RecipeDto recipeDto = new RecipeDto(0L, "Latte", 150, ingredients);
        Recipe recipe = RecipeMapper.mapToRecipe(recipeDto);
        recipe = recipeRepository.save(recipe);

        Long recipeId = recipe.getId();
        Long ingredientId = ingredient1.getId(); 
        
        mvc.perform(delete("/api/recipes/{recipeId}/delete-ingredient/{ingredientId}", recipeId, ingredientId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Ingredient deleted successfully."));
    }
    
    /**
     * Test to ensure POST /api/recipes/{recipeId}/update-ingredient/{ingredientId} works as intended
     * 
     * @throws Exception
     */
    @Test
    @Transactional
    public void testUpdateIngredientQuantity() throws Exception {
        // without saving the ingredient i was getting the wrong id for ingredient
    	// so save ingredient first
        Ingredient ingredient = new Ingredient();
        ingredient.setName("Coffee");
        ingredient.setAmount(1);

        ingredient = ingredientRepository.save(ingredient);

        // create and save recipe with the saved ingredient
        Recipe recipe = new Recipe();
        recipe.setName("Latte");
        recipe.setPrice(150);
        recipe.setIngredients(new ArrayList<>(List.of(ingredient)));

        recipe = recipeRepository.save(recipe);

        Long recipeId = recipe.getId();
        Long ingredientId = ingredient.getId();

        int newQuantity = 5;

        mvc.perform(put("/api/recipes/{recipeId}/update-ingredient/{ingredientId}", recipeId, ingredientId)
                .param("quantity", String.valueOf(newQuantity))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Fetch the updated recipe to verify the update
        Recipe updatedRecipe = recipeRepository.findById(recipeId).orElseThrow();
        for (Ingredient updatedIngredient : updatedRecipe.getIngredients()) {
            if (updatedIngredient.getId().equals(ingredientId)) {
            	assertEquals(newQuantity, updatedIngredient.getAmount());
                break;
            }
        }
        
        int invalidQuantity = -1;
        
        mvc.perform(put("/api/recipes/{recipeId}/update-ingredient/{ingredientId}", recipeId, ingredientId)
                .param("quantity", String.valueOf(invalidQuantity))
                .contentType(MediaType.APPLICATION_JSON))
        		.andExpect(status().isInsufficientStorage());
    }
    
    @Test
    @Transactional
    public void testUpdateRecipe() throws Exception {
        Ingredient ingredient1 = new Ingredient(1L, "Coffee", 2);
        Ingredient ingredient2 = new Ingredient(2L, "Milk", 1);
        List<Ingredient> ingredients = List.of(ingredient1, ingredient2);
        
        RecipeDto recipeDto = new RecipeDto(0L, "Cappuccino", 200, ingredients);
        Recipe recipe = RecipeMapper.mapToRecipe(recipeDto);
        recipe = recipeRepository.save(recipe);

        Long recipeId = recipe.getId();
        
        RecipeDto updatedRecipeDto = new RecipeDto(recipeId, "Cappuccino", 250, ingredients);
        
        mvc.perform(put("/api/recipes/{id}/update-recipe", recipeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(updatedRecipeDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Cappuccino"))
                .andExpect(jsonPath("$.price").value(250));

//        RecipeDto updatedRecipeDto2 = new RecipeDto(recipeId, "Espresso", -5, ingredients);
//        
//        mvc.perform(put("/api/recipes/{id}", recipeId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(new ObjectMapper().writeValueAsString(updatedRecipeDto2))
//                .accept(MediaType.APPLICATION_JSON))
//                .andExpect(status().isConflict());
    }
    
}