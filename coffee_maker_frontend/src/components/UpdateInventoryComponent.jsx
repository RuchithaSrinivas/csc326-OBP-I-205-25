import React, { useState, useEffect } from "react";
import { useNavigate } from 'react-router-dom';
import { getInventory, updateInventory } from "../services/InventoryService";
const UpdateInventory = () => {
return (
  <div className="w-full">
    <div className="p-8 max-w-4xl mx-auto bg-white shadow-md rounded-lg">
      <h1 className="text-lg font-medium mb-2 text-left">Update Inventory</h1>
      <div className="flex gap-8">
        <RecentUpdates />
        <UpdateQuantity />
      </div>
    </div>
  </div>
);
};
const RecentUpdates = () => {
return (
  <div className="w-1/3">
    <div className="flex justify-between items-center mb-4">
      <h3 className="text-lg font-medium">Recent Updates</h3>
    </div>
    <ul className="space-y-3">
      {/* This section can be dynamically updated based on API data */}
    </ul>
  </div>
);
};
const UpdateQuantity = () => {
const [inventory, setInventory] = useState([]);
const [selectedIngredient, setSelectedIngredient] = useState("");
const [quantity, setQuantity] = useState("");
const [error, setError] = useState("");
const [success, setSuccess] = useState("");
useEffect(() => {
  fetchInventory();
}, []);
const fetchInventory = async () => {
  try {
    const response = await getInventory();
    const ingredients = response.data.ingredients || {};
    const ingredientList = Object.keys(ingredients).sort();
    setInventory(ingredientList);
  } catch (err) {
    console.error("Error fetching inventory", err);
    setError("Failed to load inventory. Please try again.");
  }
};
const handleUpdate = async (e) => {
  e.preventDefault();
  const amount = Number(quantity);
  if (!selectedIngredient || !Number.isInteger(amount) || amount <= 0) {
    setError("Please select an ingredient and enter a valid positive quantity.");
    return;
  }
  setError("");
  try {
    await updateInventory({ ingredients: { [selectedIngredient]: amount } });
    setSuccess("Inventory updated successfully! Click on View Inventory under the Inventory dropdown to see the updated value.");
    setQuantity("");
    fetchInventory();
  } catch (err) {
    console.error("Error updating inventory", err);
    setError("Failed to update inventory. Try again later.");
  }
};
return (
  <div className="w-2/3 bg-gray-50 p-6 rounded-md shadow-md">
    <h2 className="text-lg font-medium mb-4">Update Quantity</h2>
    {error && <div className="text-red-600 mb-2">{error}</div>}
    {success && <div className="text-green-600 mb-2">{success}</div>}
    <form onSubmit={handleUpdate}>
      <label className="block mb-2 font-medium">Ingredient</label>
      <select
        className="w-full p-2 border rounded-md mb-4"
        value={selectedIngredient}
        onChange={(e) => setSelectedIngredient(e.target.value)}
      >
        <option value="">Choose an ingredient</option>
        {inventory.map((ingredient) => (
          <option key={ingredient} value={ingredient}>{ingredient}</option>
        ))}
      </select>
      <label className="block mb-2 font-medium">Quantity</label>
      <input
        type="number"
        placeholder="Updated Quantity"
        className="w-full p-2 border rounded-md mb-4"
        value={quantity}
        onChange={(e) => setQuantity(e.target.value)}
      />
      <button type="submit" className="w-full bg-blue-600 text-white py-2 rounded-md">Update</button>
    </form>
  </div>
);
};
const ErrorMessage = ({ onClose }) => {
 return (
   <div className="p-4 text-red-800 bg-red-100 border border-red-400 rounded-md">
     <p className="font-semibold">Failed to add ingredient.</p>
     <p>Please check your input and try again.</p>
   </div>
 );
};
export default UpdateInventory;

