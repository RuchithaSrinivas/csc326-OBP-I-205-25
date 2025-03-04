package edu.ncsu.csc326.coffee_maker.dto;

/**
 * Ingredient Data Transfer Object
 */
public class IngredientDto {
    /**
     * getting for id
     * @return the id
     */
    public Long getId () {
        return id;
    }

    /**
     * setter for id
     * @param id - the id to set
     */
    public void setId ( final Long id ) {
        this.id = id;
    }

    /**
     * getter for amount
     * @return the amount
     */
    public int getAmount () {
        return amount;
    }

    /**
     * setter for amount
     * @param amount - the amount to set
     */
    public void setAmount ( final int amount ) {
        this.amount = amount;
    }

	/**
	 * Getter for name field
	 * @return name - name of the Ingredient
	 */
	public String getName() {
		return name;
	}

	/**
	 * Setter for the name field
	 * @param name - name of the Ingredient
	 */
	public void setName(String name) {
		this.name = name;
	}
    
    /**
     * Default constructor
     * @param name - name of the ingredient
     * @param amount - quantity of ingredient
     */
    public IngredientDto ( final String name, final int amount ) {
        super();
        this.amount = amount;
        this.name = name;
    }

    /**
     * created for Hibernate
     */
    public IngredientDto () {
        // for Hibernate
    }

	private Long id;

	private int amount;
	
	private String name;

}