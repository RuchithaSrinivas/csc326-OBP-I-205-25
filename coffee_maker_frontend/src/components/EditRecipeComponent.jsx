
{/*this is to list all recipes. Copied over the code from given ListRecipesComponent*/}
import React, { useEffect, useState } from 'react'
import { listRecipes } from '../services/RecipesService'

const EditRecipeComponent = () => {
  return (
    <div className="p-6 max-w-lg mx-auto bg-white shadow-md rounded-lg">
	  <ListRecipesComponent/>
      <h2 className="text-xl font-bold mb-4">Edit Selected Recipe: Latte</h2>
      <div className="mb-2">
        <label className="block text-sm font-medium">Price:</label>
        <input type="number" className="w-full border p-2 rounded" placeholder="Enter price" />
      </div>
      <h3 className="text-lg font-semibold mt-4">Ingredients</h3>
      <div className="mb-2">
        <label className="block text-sm font-medium">Milk:</label>
        <input type="number" className="w-full border p-2 rounded" placeholder="Enter quantity" />
      </div>
      <div className="mb-2">
        <label className="block text-sm font-medium">Chocolate:</label>
        <input type="number" className="w-full border p-2 rounded" placeholder="Enter quantity" />
      </div>
      <div className="mb-4">
        <label className="block text-sm font-medium">Whipped Cream:</label>
        <input type="number" className="w-full border p-2 rounded" placeholder="Enter quantity" />
      </div>
      <button className="w-full bg-blue-500 text-black py-2 rounded hover:bg-blue-600">Save</button>
    </div>
  );
};

/** Lists all the recipes and provide the option to create a new recipe
 * and delete an existing recipe.
 */
const ListRecipesComponent = () => {

    const [recipes, setRecipes] = useState([])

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

    return (
        <div className="container">
            <h2 className="text-center">List of Recipes</h2>
            <table className="table table-striped table-bordered">
                <thead>
                    <tr>
                        <th>Recipe Name</th>
                        <th>Recipe Price</th>
                        <th>Amount Coffee</th>
                        <th>Amount Milk</th>
                        <th>Amount Sugar</th>
                        <th>Amount Chocolate</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {
                        recipes.map(recipe => 
                        <tr key={recipe.id}>
                            <td>{recipe.name}</td>
                            <td>{recipe.price}</td>
                            <td>{recipe.coffee}</td>
                            <td>{recipe.milk}</td>
                            <td>{recipe.sugar}</td>
                            <td>{recipe.chocolate}</td>
							{/*doesn't have ingredientDto in recipe yet*/}
                        </tr>)
                    }
                </tbody>
            </table>
        </div>
    )
};

export default EditRecipeComponent;