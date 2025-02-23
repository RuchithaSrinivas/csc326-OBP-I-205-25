import React, { useEffect, useState } from 'react'
import { listRecipes } from '../services/RecipesService'
import { makeRecipe } from '../services/MakeRecipeService'

/** Provides functionality to make a recipe, pay for it, and receive change.*/
const ListRecipesComponent = () => {

    const [recipes, setRecipes] = useState([])
    const [amtPaid, setAmtPaid] = useState([])
    const [change, setChange] = useState([])
	const [orderSuccess, setOrderSuccess] = useState("")
    const [errors, setErrors] = useState( {
        general: ""
    })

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

    function craftRecipe(name, amtPaid) {
		if (validateForm()) {
	        makeRecipe(name, amtPaid).then((response) => {
	            getAllRecipes()
	            setAmtPaid("")
	            setChange(response.data)
				setOrderSuccess(`${name} ordered successfully!`)
				setErrors({ ...errors, general: ""})
	        }).catch(error => {
	            console.error(error)
	            const errorsCopy = {... errors}
	            if (error.response.status == 409) {
	                errorsCopy.general = "Insufficient funds to pay."
	            } 
	            if (error.response.status == 400) {
	                errorsCopy.general = "Insufficient inventory."
	            }
	            setErrors(errorsCopy)
				setOrderSuccess("")
	        })
		}
    }

    function validateForm() {
        let valid = true
        const errorsCopy = {... errors}

        if (amtPaid < 0 || isNaN(amtPaid)) {
            errorsCopy.general = "Amount paid must be a positive integer."
			valid = false
        }

        setErrors(errorsCopy)
        return valid
    }

    function getGeneralErrors() {
        if (errors.general) {
            return <div className="p-3 mb-2 bg-danger text-white">{errors.general}</div>
        }
    }

    return (
        <div className="container">
            <h2 className="text-center">List of Recipes</h2>
            { getGeneralErrors() }
			{orderSuccess && <div className="p-3 mb-2 bg-success text-white">{orderSuccess}</div>}
            <br /><br />
            <div className="card-body">
                <form>
                    <div className="form-group mb-2">
						<div className="row">
							<div className="col-md-6">
								<label className="form-label">Amount Paid</label>
		                        <input
		                            type="text"
		                            name="amtPaid"
		                            placeholder="How much are you paying?"
		                            value={amtPaid}
		                            onChange={(e) => setAmtPaid(e.target.value)}
		                            className={`form-control ${errors.general ? "is-invalid":""}`}
		                        >
		                        </input>
							</div>
							<div className="col-md-6">
								<label className="form-label">Change</label>
								<input
									type="text"
									disabled
									className="form-control"
									value={change}
								/>
							</div>
						</div>
                    </div>
                </form>
            </div>

            <table className="table table-striped table-bordered">
                <thead>
                    <tr>
                        <th>Recipe Name</th>
                        <th>Recipe Price</th>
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
                                <button className="btn btn-primary" onClick={() => craftRecipe(recipe.name, amtPaid)}
                                    style={{marginLeft: '10px'}}
                                >Make Recipe</button>
                            </td>
                        </tr>)
                    }
                </tbody>
            </table>
        </div>
    )

}

export default ListRecipesComponent