import { useEffect, useState, useCallback } from 'react'
import { getRecipe, editRecipe, updateIngredientQuantity, deleteIngredient, addIngredientsToRecipe } from '../services/RecipesService'
import { getAllIngredients } from '../services/IngredientService'
import { useNavigate, useParams } from 'react-router-dom'

const EditRecipeComponent = () => {
    const [recipe, setRecipe] = useState({
        name: "",
        price: "",
        ingredients: []
    })
    const [availableIngredients, setAvailableIngredients] = useState([])
    const [selectedIngredient, setSelectedIngredient] = useState("")
    const [newIngredientAmount, setNewIngredientAmount] = useState("")

    const navigator = useNavigate()
    const { name } = useParams()

    const [errors, setErrors] = useState({
        general: "",
        price: "",
        ingredients: "",
        newAmount: ""
    })

    const fetchRecipeData = useCallback(async () => {
        try {
            const [recipeResponse, ingredientsResponse] = await Promise.all([
                getRecipe(name),
                getAllIngredients()
            ])
            setRecipe(recipeResponse.data)
            setAvailableIngredients(ingredientsResponse.data)
        } catch (error) {
            console.error('Error fetching data:', error)
            if (error.response?.status === 404) {
                setErrors(prev => ({
                    ...prev,
                    general: "Recipe not found or was deleted."
                }))
            }
        }
    }, [name])

    useEffect(() => {
        fetchRecipeData()
    }, [fetchRecipeData])

    const validateForm = useCallback(() => {
        let valid = true
        const errorsCopy = { ...errors }

        if (!recipe.price || recipe.price <= 0 || !Number.isInteger(Number(recipe.price))) {
            errorsCopy.price = "Price must be a positive integer"
            valid = false
        } else {
            errorsCopy.price = ""
        }

        if (!recipe.ingredients || recipe.ingredients.length === 0) {
            errorsCopy.general = "Recipe must have at least one ingredient"
            valid = false
        } else {
            errorsCopy.general = ""
        }

        setErrors(errorsCopy)
        return valid
    }, [recipe.price, recipe.ingredients, errors])

    const updateRecipe = async (e) => {
        e.preventDefault()

        if (validateForm()) {
            try {
                await editRecipe(recipe.id, recipe) // Note: Still using ID for update
                navigator('/recipes')
            } catch (error) {
                console.error('Error updating recipe:', error)
                if (error.response?.status === 404) {
                    setErrors(prev => ({
                        ...prev,
                        general: "Recipe not found or was deleted."
                    }))
                }
            }
        }
    }

    const handleIngredientUpdate = async (ingredientId, newAmount) => {
        const amount = Number(newAmount)
        if (!amount || amount <= 0 || !Number.isInteger(amount)) {
            setErrors(prev => ({...prev, ingredients: "Amount must be a positive integer"}))
            return
        }

        try {
            const response = await updateIngredientQuantity(recipe.id, ingredientId, amount)
            setRecipe(response.data)
            setErrors(prev => ({...prev, ingredients: ""}))
        } catch (error) {
            console.error('Error updating ingredient:', error)
            setErrors(prev => ({...prev, ingredients: "Failed to update ingredient amount"}))
        }
    }

    const handleIngredientDelete = async (ingredientId) => {
        if (recipe.ingredients.length <= 1) {
            setErrors(prev => ({...prev, general: "Recipe must have at least one ingredient"}))
            return
        }

        try {
            await deleteIngredient(recipe.id, ingredientId)
            setRecipe(prev => ({
                ...prev,
                ingredients: prev.ingredients.filter(ing => ing.id !== ingredientId)
            }))
        } catch (error) {
            console.error('Error deleting ingredient:', error)
            setErrors(prev => ({...prev, general: "Failed to delete ingredient"}))
        }
    }

    const handleAddIngredient = async (e) => {
        e.preventDefault()

        if (!selectedIngredient || !newIngredientAmount) {
            setErrors(prev => ({...prev, newAmount: "Please select an ingredient and enter an amount"}))
            return
        }

        const amount = Number(newIngredientAmount)
        if (!amount || amount <= 0 || !Number.isInteger(amount)) {
            setErrors(prev => ({...prev, newAmount: "Amount must be a positive integer"}))
            return
        }

        const newIngredient = {
            name: selectedIngredient,
            amount: amount
        }

        try {
            const response = await addIngredientsToRecipe(recipe.id, [newIngredient])
            setRecipe(response.data)
            setSelectedIngredient("")
            setNewIngredientAmount("")
            setErrors(prev => ({...prev, newAmount: ""}))
        } catch (error) {
            console.error('Error adding ingredient:', error)
            setErrors(prev => ({...prev, newAmount: "Failed to add ingredient"}))
        }
    }

    return (
        <div className="container">
            <br /><br />
            <div className="row">
                <div className="card col-md-6 offset-md-3">
                    <h2 className="text-center">Edit Recipe</h2>
                    <div className="card-body">
                        {errors.general && (
                            <div>
                                <div className="alert alert-danger">{errors.general}</div>
                                <button
                                    className="btn btn-secondary mb-3"
                                    onClick={() => navigator('/recipes')}
                                >
                                    Back to Recipes
                                </button>
                            </div>
                        )}

                        <form>
                            <div className="form-group mb-2">
                                <label className="form-label">Recipe Name</label>
                                <input
                                    type="text"
                                    disabled
                                    value={recipe.name}
                                    className="form-control"
                                />
                            </div>

                            <div className="form-group mb-2">
                                <label className="form-label">Recipe Price</label>
                                <input
                                    type="number"
                                    placeholder="Enter Recipe Price (as an integer)"
                                    value={recipe.price}
                                    onChange={(e) => setRecipe({...recipe, price: e.target.value})}
                                    className={`form-control ${errors.price ? "is-invalid" : ""}`}
                                />
                                {errors.price && <div className="invalid-feedback">{errors.price}</div>}
                            </div>

                            <h4 className="mt-4">Current Ingredients</h4>
                            {errors.ingredients && <div className="alert alert-danger">{errors.ingredients}</div>}

                            {recipe.ingredients.map(ingredient => (
                                <div key={ingredient.id} className="input-group mb-2">
                                    <input
                                        type="text"
                                        disabled
                                        value={ingredient.name}
                                        className="form-control"
                                    />
                                    <input
                                        type="number"
                                        value={ingredient.amount}
                                        onChange={(e) => handleIngredientUpdate(ingredient.id, e.target.value)}
                                        className="form-control"
                                        placeholder="Amount"
                                    />
                                    <button
                                        className="btn btn-danger"
                                        onClick={() => handleIngredientDelete(ingredient.id)}
                                        type="button"
                                    >
                                        Remove
                                    </button>
                                </div>
                            ))}

                            <h4 className="mt-4">Add New Ingredient</h4>
                            {errors.newAmount && <div className="alert alert-danger">{errors.newAmount}</div>}

                            <div className="input-group mb-3">
                                <select
                                    className="form-select"
                                    value={selectedIngredient}
                                    onChange={(e) => setSelectedIngredient(e.target.value)}
                                >
                                    <option value="">Select Ingredient</option>
                                    {availableIngredients.map(ingredient => (
                                        <option key={ingredient.id} value={ingredient.name}>
                                            {ingredient.name}
                                        </option>
                                    ))}
                                </select>
                                <input
                                    type="number"
                                    className="form-control"
                                    placeholder="Amount"
                                    value={newIngredientAmount}
                                    onChange={(e) => setNewIngredientAmount(e.target.value)}
                                />
                                <button
                                    className="btn btn-success"
                                    onClick={handleAddIngredient}
                                    type="button"
                                >
                                    Add
                                </button>
                            </div>

                            <button className="btn btn-primary" onClick={updateRecipe}>Update Recipe</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    )
}

export default EditRecipeComponent
