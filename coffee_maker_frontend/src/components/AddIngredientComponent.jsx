import React, { useState } from "react";

const AddIngredientComponent = () => {
  return (
    <div className="w-full">
      <div className="p-8 max-w-4xl mx-auto bg-white shadow-md rounded-lg">
        <h1 className="text-lg font-medium mb-2 text-left" >Add Ingredient</h1>
        <div className="flex gap-8">
          <IngredientUpdates />
          <AddIngredientForm />
        </div>
      </div>
    </div>
  );
};

const IngredientUpdates = () => {
  return (
    <div className="w-1/3">
      <div className="flex justify-between items-center mb-4">
        <h3 className="text-lg font-medium">Existing Inventory</h3>
        <a href="#" className="text-blue-500 hover:underline">See all</a>
      </div>
      <ul className="space-y-3">
        {[
          { name: "Coffee", time: "Yesterday, 12:49 PM", quantity: "- 20 units" },
          { name: "Sugar", time: "Yesterday, 12:49 PM", quantity: "- 100 units" },
          { name: "Whip Cream", time: "Yesterday, 12:49 PM", quantity: "- 10 units" },,
        ].map((item, index) => (
          <li key={index} className="p-4 bg-gray-50 rounded-md shadow-sm flex justify-between">
            <div>
              <p className="font-medium">{item.name}</p>
              <p className="text-sm text-gray-500">{item.time}</p>
            </div>
            <p className="text-gray-700 font-semibold">{item.quantity}</p>
          </li>
        ))}
      </ul>
    </div>
  );
};

const AddIngredientForm = () => {
  return (
    <div className="w-2/3 bg-gray-50 p-6 rounded-md shadow-md">
      <h2 className="text-lg font-medium mb-4">Add an Ingredient</h2>
      <form>
        <label className="block mb-2 font-medium">Ingredient</label>
        <input
          type="text"
          placeholder="Name"
          className="w-full p-2 border rounded-md mb-4"
        />
        <label className="block mb-2 font-medium">Quantity</label>
        <input
          type="text"
          placeholder="Units"
          className="w-full p-2 border rounded-md mb-4"
        />
        <button className="w-full bg-blue-600 text-white py-2 rounded-md">Add Ingredient</button>
      </form>
    </div>
  );
};

const IngredientErrorMessage = ({ onClose }) => {
  return (
    <div className="fixed inset-0 flex items-center justify-center bg-gray-900 bg-opacity-50">
      <div className="bg-white p-6 rounded-lg shadow-lg text-center">
        <h2 className="text-xl font-bold text-red-600">Hmm.... ⚠️</h2>
        <p className="mt-2 text-gray-700">Seems like an invalid input value was entered.</p>
        <p className="text-gray-700">Please ensure all fields are correctly filled out before adding the ingredient.</p>
        <button onClick={onClose} className="mt-4 px-4 py-2 bg-gray-300 rounded-md">Return</button>
      </div>
    </div>
  );
};

export default AddIngredientComponent;
