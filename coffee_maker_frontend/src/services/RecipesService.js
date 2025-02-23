import axios from "axios"

const REST_API_BASE_URL = "http://localhost:8080/api/recipes"

export const listRecipes = () => axios.get(REST_API_BASE_URL)

export const createRecipe = (recipe) => axios.post(REST_API_BASE_URL, recipe)

export const getRecipe = (id) => axios.get(REST_API_BASE_URL + "/" + id)

export const deleteRecipe = (id) => axios.delete(REST_API_BASE_URL + "/" + id)

export const editRecipe = (id, recipe) =>
    axios.put(REST_API_BASE_URL + "/" + id + "/update-recipe", recipe)

export const deleteIngredient = (recipeId, ingredientId) =>
    axios.delete(REST_API_BASE_URL + "/" + recipeId + "/delete-ingredient/" + ingredientId)

export const updateIngredientQuantity = (recipeId, ingredientId, quantity) =>
    axios.put(REST_API_BASE_URL + "/" + recipeId + "/update-ingredient/" + ingredientId + "?quantity=" + quantity)

export const addIngredientsToRecipe = (recipeId, ingredients) =>
    axios.post(REST_API_BASE_URL + "/" + recipeId + "/add-ingredients", ingredients)
