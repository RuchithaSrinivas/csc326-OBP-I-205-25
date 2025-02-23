import { useState, useEffect } from 'react';
import { createRecipe, addIngredientsToRecipe } from '../services/RecipesService';
import { getAllIngredients } from '../services/IngredientService';
import { useNavigate } from 'react-router-dom';

const AddRecipeComponent = () => {
   const [recipe, setRecipe] = useState({
       name: "",
       price: "",
       ingredients: []
   });
   const [availableIngredients, setAvailableIngredients] = useState([]);
   const [selectedIngredient, setSelectedIngredient] = useState("");
   const [newIngredientAmount, setNewIngredientAmount] = useState("");
   const navigate = useNavigate();
   const [errors, setErrors] = useState({
       general: "",
       name: "",
       price: "",
       ingredients: "",
       newAmount: ""
   });
   useEffect(() => {
       const fetchIngredients = async () => {
           try {
               const response = await getAllIngredients();
               setAvailableIngredients(response.data);
           } catch (error) {
               console.error("Error fetching ingredients:", error);
           }
       };
       fetchIngredients();
   }, []);
   const validateForm = () => {
       let valid = true;
       const errorsCopy = { ...errors };
       if (!recipe.name.trim()) {
           errorsCopy.name = "Recipe name is required";
           valid = false;
       } else {
           errorsCopy.name = "";
       }
       if (!recipe.price || recipe.price <= 0 || !Number.isInteger(Number(recipe.price))) {
           errorsCopy.price = "Price must be a positive integer";
           valid = false;
       } else {
           errorsCopy.price = "";
       }
       if (recipe.ingredients.length === 0) {
           errorsCopy.ingredients = "Recipe must have at least one ingredient";
           valid = false;
       } else {
           errorsCopy.ingredients = "";
       }
       setErrors(errorsCopy);
       return valid;
   };
   const saveRecipe = async (e) => {
       e.preventDefault();
       if (validateForm()) {
           try {
               const response = await createRecipe(recipe);
               const recipeId = response.data.id;
				try {
					if (recipe.ingredients.length > 0) {
						await addIngredientsToRecipe(recipeId, recipe.ingredients);
					}
				} catch (ingredientError) {
					console.error("Error adding ingredients:", ingredientError);
				}
               navigate('/recipes');
           } catch (error) {
               console.error("Error adding recipe:", error);
				if (error.response && error.response.status === 409) {
					setErrors(prev => ({
						...prev,
						name: "A recipe with this name already exists. Please choose a different name."
					}));
				}
				else {
					setErrors(prev => ({
						...prev,
						general: "Failed to create recipe. Please try again."
					}));
				}
           }
       }
   };
   const handleAddIngredient = (e) => {
       e.preventDefault();
       if (!selectedIngredient || !newIngredientAmount ) {
           setErrors(prev => ({
               ...prev,
               newAmount: "Please select an ingredient, and enter an amount."
           }));
           return;
       }
       const amount = Number(newIngredientAmount);
       if (!amount || amount <= 0 || !Number.isInteger(amount)) {
           setErrors(prev => ({ ...prev, newAmount: "Amount must be a positive integer" }));
           return;
       }
       setRecipe(prev => ({
           ...prev,
           ingredients: [
               ...prev.ingredients,
               { name: selectedIngredient, amount }
           ]
       }));
       setSelectedIngredient("");
       setNewIngredientAmount("");
       setErrors(prev => ({ ...prev, newAmount: "" }));
   };
   const handleIngredientUpdate = (index, field, value) => {
       const updatedIngredients = [...recipe.ingredients];
       updatedIngredients[index][field] = value;
       setRecipe({ ...recipe, ingredients: updatedIngredients });
   };
   const handleIngredientDelete = (index) => {
       const updatedIngredients = recipe.ingredients.filter((_, i) => i !== index);
       setRecipe({ ...recipe, ingredients: updatedIngredients });
   };
   return (
       <div className="container">
           <br /><br />
           <div className="row">
               <div className="card col-md-6 offset-md-3">
                   <h2 className="text-center">Add Recipe</h2>
                   <div className="card-body">
                       {errors.general && <div className="alert alert-danger">{errors.general}</div>}
                       <form>
                           <div className="form-group mb-2">
                               <label className="form-label">Recipe Name</label>
                               <input
                                   type="text"
                                   placeholder="Enter Recipe Name"
                                   value={recipe.name}
                                   onChange={(e) => setRecipe({ ...recipe, name: e.target.value })}
                                   className={`form-control ${errors.name ? "is-invalid" : ""}`}
                               />
                               {errors.name && <div className="invalid-feedback">{errors.name}</div>}
                           </div>
                           <div className="form-group mb-2">
                               <label className="form-label">Recipe Price</label>
                               <input
                                   type="number"
                                   placeholder="Enter Recipe Price (as an integer)"
                                   value={recipe.price}
                                   onChange={(e) => setRecipe({ ...recipe, price: e.target.value })}
                                   className={`form-control ${errors.price ? "is-invalid" : ""}`}
                               />
                               {errors.price && <div className="invalid-feedback">{errors.price}</div>}
                           </div>
                           <h4 className="mt-4">Ingredients</h4>
                           {errors.ingredients && <div className="alert alert-danger">{errors.ingredients}</div>}
                           {recipe.ingredients.map((ingredient, index) => (
                               <div key={index} className="input-group mb-2">
                                   <input
                                       type="text"
                                       disabled
                                       value={ingredient.name}
                                       className="form-control"
                                   />
                                   <input
                                       type="number"
                                       value={ingredient.amount}
                                       onChange={(e) => handleIngredientUpdate(index, 'amount', e.target.value)}
                                       className="form-control"
                                   />
                                   <button
                                       className="btn btn-danger"
                                       onClick={() => handleIngredientDelete(index)}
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
                               <button className="btn btn-success" onClick={handleAddIngredient} type="button">
                                   Add
                               </button>
                           </div>
                           <button className="btn btn-primary" onClick={saveRecipe}>Save Recipe</button>
                           <button className="btn btn-secondary ms-2" onClick={() => navigate('/recipes')}>
                               Cancel
                           </button>
                       </form>
                   </div>
               </div>
           </div>
       </div>
   );
};
export default AddRecipeComponent;