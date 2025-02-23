import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { createIngredient } from '../services/IngredientService'

const AddIngredientComponent = () => {
    const [name, setName] = useState("")
    const [amount, setAmount] = useState("")
    const navigator = useNavigate()

    const [errors, setErrors] = useState({
        general: "",
        name: "",
        amount: ""
    })

    const validateForm = () => {
        let valid = true
        const errorsCopy = { ...errors }

        if (!name.trim()) {
            errorsCopy.name = "Ingredient name is required"
            valid = false
        } else {
            errorsCopy.name = ""
        }

        // Amount validation
        const amountNum = Number(amount)
        if (!amount || amountNum <= 0 || !Number.isInteger(amountNum)) {
            errorsCopy.amount = "Amount must be a positive integer"
            valid = false
        } else {
            errorsCopy.amount = ""
        }

        setErrors(errorsCopy)
        return valid
    }

    const handleSubmit = async (e) => {
        e.preventDefault()

        if (validateForm()) {
            const ingredient = {
                name: name.trim(),
                amount: parseInt(amount)
            }

            try {
                await createIngredient(ingredient)
                navigator('/inventory')
            } catch (error) {
                console.error('Error adding ingredient:', error)
                if (error.response?.status === 409) {
                    setErrors(prev => ({
                        ...prev,
                        general: "An ingredient with this name already exists"
                    }))
                } else {
                    setErrors(prev => ({
                        ...prev,
                        general: "Failed to add ingredient. Please try again."
                    }))
                }
            }
        }
    }

    return (
        <div className="container">
            <br /><br />
            <div className="row">
                <div className="card col-md-6 offset-md-3">
                    <h2 className="text-center">Add New Ingredient</h2>
                    <div className="card-body">
                        {errors.general && <div className="alert alert-danger">{errors.general}</div>}

                        <form>
                            <div className="form-group mb-2">
                                <label className="form-label">Ingredient Name</label>
                                <input
                                    type="text"
                                    placeholder="Enter ingredient name"
                                    value={name}
                                    onChange={(e) => setName(e.target.value)}
                                    className={`form-control ${errors.name ? "is-invalid" : ""}`}
                                />
                                {errors.name && <div className="invalid-feedback">{errors.name}</div>}
                            </div>

                            <div className="form-group mb-2">
                                <label className="form-label">Initial Amount</label>
                                <input
                                    type="number"
                                    placeholder="Enter initial amount"
                                    value={amount}
                                    onChange={(e) => setAmount(e.target.value)}
                                    className={`form-control ${errors.amount ? "is-invalid" : ""}`}
                                />
                                {errors.amount && <div className="invalid-feedback">{errors.amount}</div>}
                            </div>

                            <div className="mt-3">
                                <button className="btn btn-success me-2" onClick={handleSubmit}>
                                    Add Ingredient
                                </button>
                                <button
                                    className="btn btn-secondary"
                                    onClick={() => navigator('/recipes')}
                                    type="button"
                                >
                                    Back to Inventory
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    )
}

export default AddIngredientComponent
