import { NavLink } from 'react-router-dom';
import { useState } from 'react';

/** Code for the Header of the webpage. */
const HeaderComponent = () => {
	const [isDropdownOpen, setIsDropdownOpen] = useState(false);
	const [isRecipeDropOpen, setIsRecipeDropOpen] = useState(false);

  const closeDropdown = () => setIsDropdownOpen(false);
  
  const closeRecipeDrop = () => setIsRecipeDropOpen(false);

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
                  onClick={() => {setIsDropdownOpen(!isDropdownOpen); setIsRecipeDropOpen(false);}}
                >
                  Inventory
                </a>
                {isDropdownOpen && (
                  <div className="dropdown-menu show" aria-labelledby="inventoryDropdown">
                    <NavLink className="dropdown-item" to="/inventory" onClick={closeDropdown}>View Inventory</NavLink>
                    <NavLink className="dropdown-item" to="/update-inventory" onClick={closeDropdown}>Update Inventory</NavLink>
                  </div>
                )}
              </li>
			  
			  {/* Recipe Dropdown */}
			  <li className="nav-item dropdown">
			    <a
			      className="nav-link dropdown-toggle"
			      href="#"
			      id="recipeDropdown"
			      role="button"
			      onClick={() => {setIsRecipeDropOpen(!isRecipeDropOpen); setIsDropdownOpen(false);}}
			    >
			      Recipes
			    </a>
			    {isRecipeDropOpen && (
			      <div className="dropdown-menu show" aria-labelledby="inventoryDropdown">
			        <NavLink className="dropdown-item" to="/add-recipe" onClick={closeRecipeDrop}>Add Recipe</NavLink>
					<NavLink className="dropdown-item" to="/recipes" onClick={closeRecipeDrop}>List Recipes</NavLink>
			      </div>
			    )}
			  </li>
			  
              <li className="nav-item">
                <NavLink className="nav-link" to="/make-recipe">Make Recipe</NavLink>
              </li>
              <li className="nav-item">
                <NavLink className="nav-link" to="/add-ingredient">Add Ingredient</NavLink>
              </li>
			  
            </ul>
          </div>
        </nav>
      </header>
    </div>
  );
};

export default HeaderComponent;
