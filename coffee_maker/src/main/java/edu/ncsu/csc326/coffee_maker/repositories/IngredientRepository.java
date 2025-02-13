package edu.ncsu.csc326.coffee_maker.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.ncsu.csc326.coffee_maker.entity.Ingredient;

/**
 * Repository interface for {@link Ingredient} entities.
 *
 * <p>
 * This interface extends {@link JpaRepository} to provide basic CRUD operations
 * for the {@link Ingredient} entity. Additionally, it defines custom query
 * methods for retrieving ingredients based on specific criteria.
 * </p>
 */
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    /**
     * Finds an {@link Ingredient} by its name.
     *
     * @param name
     *            the name of the ingredient to find
     * @return an {@link Optional} containing the {@link Ingredient} if found,
     *         otherwise empty
     */
    Optional<Ingredient> findByName ( String name );
}
