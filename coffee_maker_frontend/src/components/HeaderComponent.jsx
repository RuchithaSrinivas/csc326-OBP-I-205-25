import { NavLink } from 'react-router-dom';
import { useState } from 'react';

/** Code for the Header of the webpage. */
const HeaderComponent = () => {
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);

  const closeDropdown = () => setIsDropdownOpen(false);

  return (
    <div>
      <header>
        <nav className="navbar navbar-expand-lg navbar-dark bg-dark sticky-top">
          <a className="navbar-brand" href="http://localhost:3000">Coffee Maker</a>
          <div className="collapse navbar-collapse" id="navbarNav">
            <ul className="navbar-nav">

              {/* Inventory Dropdown */}
              <li className="nav-item dropdown">
                <a
                  className="nav-link dropdown-toggle"
                  href="#"
                  id="inventoryDropdown"
                  role="button"
                  onClick={() => setIsDropdownOpen(!isDropdownOpen)}
                >
                  Inventory
                </a>
                {isDropdownOpen && (
                  <div className="dropdown-menu show" aria-labelledby="inventoryDropdown">
                    <NavLink className="dropdown-item" to="/inventory" onClick={closeDropdown}>View Inventory</NavLink>
                    <NavLink className="dropdown-item" to="/update-inventory" onClick={closeDropdown}>Update Inventory</NavLink>
                    <NavLink className="dropdown-item" to="/add-ingredient" onClick={closeDropdown}>Add Ingredient</NavLink>
                  </div>
                )}
              </li>
              <li className="nav-item">
                <NavLink className="nav-link" to="/recipes">Recipes</NavLink>
              </li>
			  <li className="nav-item">
			    <NavLink className="nav-link" to="/add-recipe">Add Recipe</NavLink>
			  </li>
			  <li className="nav-item">
			    <NavLink className="nav-link" to="/recipes">Delete Recipe</NavLink>
			  </li>
			  <li className="nav-item">
			    <NavLink className="nav-link" to="/edit-recipe">Edit Recipe</NavLink>
			  </li>
			  <li className="nav-item">
			    <NavLink className="nav-link" to="/recipes">Order Beverage</NavLink>
			  </li>
            </ul>
          </div>
        </nav>
      </header>
    </div>
  );
};

export default HeaderComponent;
