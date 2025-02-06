import React, { useState } from "react";

const UpdateInventory = () => {
  return (
    <div className="w-full">
      <div className="p-8 max-w-4xl mx-auto bg-white shadow-md rounded-lg">
        <h1 className="text-lg font-medium mb-2 text-left" >Update Inventory</h1>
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
        <h3 className="text-lg font-medium" >Recent Updates</h3>
        <a href="#" className="text-blue-500 hover:underline">See all</a>
      </div>
      <ul className="space-y-3">
        {[
          { name: "Coffee", time: "Yesterday, 12:49 PM", quantity: "- 20 units" },
          { name: "Sugar", time: "Yesterday, 12:49 PM", quantity: "- 100 units" },
          { name: "Whip Cream", time: "Yesterday, 12:49 PM", quantity: "- 10 units" },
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

const UpdateQuantity = () => {
  return (
    <div className="w-2/3 bg-gray-50 p-6 rounded-md shadow-md">
      <h2 className="text-lg font-medium mb-4">Update Quantity</h2>
      <form>
        <label className="block mb-2 font-medium">Ingredient</label>
        <select className="w-full p-2 border rounded-md mb-4">
          <option>Choose an ingredient</option>
          <option>Coffee</option>
          <option>Sugar</option>
          <option>Whip Cream</option>
        </select>
        <label className="block mb-2 font-medium">Quantity</label>
        <input
          type="text"
          placeholder="Updated Quantity"
          className="w-full p-2 border rounded-md mb-4"
        />
        <button className="w-full bg-blue-600 text-white py-2 rounded-md">Update</button>
      </form>
    </div>
  );
};

const ErrorMessage = ({ onClose }) => {
  return (
    <div className="fixed inset-0 flex items-center justify-center bg-gray-900 bg-opacity-50">
      <div className="bg-white p-6 rounded-lg shadow-lg text-center">
        <h2 className="text-xl font-bold text-red-600">Hmm.... ⚠️</h2>
        <p className="mt-2 text-gray-700">Seems like an invalid quantity value was entered.</p>
        <p className="text-gray-700">Please enter a value greater than zero to update your desired ingredient.</p>
        <button onClick={onClose} className="mt-4 px-4 py-2 bg-gray-300 rounded-md">Return</button>
      </div>
    </div>
  );
};

export default UpdateInventory;
