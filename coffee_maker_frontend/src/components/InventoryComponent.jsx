import { useEffect, useState } from 'react'
import { getInventory } from '../services/InventoryService'
import { useNavigate } from 'react-router-dom'

const InventoryComponent = () => {
    const [ingredients, setIngredients] = useState([])
    const navigator = useNavigate()

    useEffect(() => {
        loadInventory()
    }, [])

    function loadInventory() {
        getInventory().then((response) => {
            // Get the ingredients map from the response
            const inventory = response.data.ingredients || {}

            // Convert the map into an array of objects
            const ingredientsList = Object.entries(inventory).map(([name, amount]) => ({
                name: name,
                amount: amount
            })).sort((a, b) => a.name.localeCompare(b.name)) // Sort alphabetically

            setIngredients(ingredientsList)
        }).catch(error => {
            console.error('Error loading inventory:', error)
        })
    }

    function addNewIngredient() {
        navigator('/add-ingredient')
    }

    function updateInventory() {
        navigator('/update-inventory')
    }

    return (
        <div className="container">
            <h2 className="text-center">Current Inventory</h2>
            <div className="mb-3">
                <button
                    className="btn btn-primary me-2"
                    onClick={addNewIngredient}
                >
                    Add New Ingredient
                </button>
                <button
                    className="btn btn-success"
                    onClick={updateInventory}
                >
                    Update Inventory
                </button>
            </div>
            <div className="table-responsive">
                <table className="table table-striped table-bordered">
                    <thead>
                        <tr>
                            <th>Ingredient Name</th>
                            <th>Current Amount</th>
                        </tr>
                    </thead>
                    <tbody>
                        {ingredients.length > 0 ? (
                            ingredients.map(ingredient => (
                                <tr key={ingredient.name}>
                                    <td>{ingredient.name}</td>
                                    <td>{ingredient.amount}</td>
                                </tr>
                            ))
                        ) : (
                            <tr>
                                <td colSpan="2" className="text-center">
                                    No ingredients in inventory
                                </td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    )
}

export default InventoryComponent
