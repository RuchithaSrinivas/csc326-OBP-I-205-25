import axios from "axios"

const REST_API_BASE_URL = "http://localhost:8080/api/ingredients"

export const getAllIngredients = () => axios.get(REST_API_BASE_URL)

export const getIngredient = (id) => axios.get(REST_API_BASE_URL + "/" + id)

export const createIngredient = (ingredient) => axios.post(REST_API_BASE_URL, ingredient)

export const deleteIngredient = (id) => axios.delete(REST_API_BASE_URL + "/" + id)
