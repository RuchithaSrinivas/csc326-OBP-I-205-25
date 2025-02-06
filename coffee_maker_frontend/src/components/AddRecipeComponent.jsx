import React from "react";

const AddRecipeComponent = () => {
  return (
    <div className="p-6 max-w-lg mx-auto bg-white shadow-md rounded-lg">
      <h2 className="text-xl font-bold mb-4">Add Recipe</h2>
      <div className="mb-2">
        <label className="block text-sm font-medium">Recipe Name:</label>
        <input type="text" className="w-full border p-2 rounded" placeholder="Enter recipe name" />
      </div>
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
      <button className="w-full bg-blue-500 text-black py-2 rounded hover:bg-blue-600">Add</button>
    </div>
  );
};

export default AddRecipeComponent;
