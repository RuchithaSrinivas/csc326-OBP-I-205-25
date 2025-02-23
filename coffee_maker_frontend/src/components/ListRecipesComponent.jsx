import React, { useEffect, useState } from 'react'
import { listRecipes, deleteRecipe } from '../services/RecipesService'
import { useNavigate } from 'react-router-dom'

const ListRecipesComponent = () => {
    const [recipes, setRecipes] = useState([])
    const navigator = useNavigate();

    useEffect(() => {
        getAllRecipes()
    }, [])

    function getAllRecipes() {
        listRecipes().then((response) => {
            setRecipes(response.data)
        }).catch(error => {
            console.error(error)
        })
    }

    function addNewRecipe() {
        navigator('/add-recipe')
    }

    function editRecipe(name) {
        navigator(`/edit-recipe/${encodeURIComponent(name)}`)
    }

    function removeRecipe(id) {
        deleteRecipe(id).then((response) => {
            getAllRecipes()
        }).catch(error => {
            console.error(error)
        })
    }

    return (
        <div className="container">
            <h2 className="text-center">List of Recipes</h2>
            <button className="btn btn-primary mb-2" onClick={addNewRecipe}>Add Recipe</button>
            <table className="table table-striped table-bordered">
                <thead>
                    <tr>
                        <th>Recipe Name</th>
                        <th>Recipe Price</th>
                        <th>Ingredients</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {
                        recipes.map(recipe =>
                            <tr key={recipe.id}>
                                <td>{recipe.name}</td>
                                <td>{recipe.price}</td>
                                <td>
                                    {recipe.ingredients?.map(ing =>
                                        `${ing.name}: ${ing.amount}`
                                    ).join(', ')}
                                </td>
                                <td>
                                    <button
                                        className="btn btn-info me-2"
                                        onClick={() => editRecipe(recipe.name)}
                                    >
                                        Edit
                                    </button>
                                    <button
                                        className="btn btn-danger"
                                        onClick={() => removeRecipe(recipe.id)}
                                    >
                                        Delete
                                    </button>
                                </td>
                            </tr>
                        )
                    }
                </tbody>
            </table>
        </div>
    )
}

export default ListRecipesComponent
