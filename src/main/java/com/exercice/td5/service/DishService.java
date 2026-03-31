package com.exercice.td5.service;

import com.exercice.td5.dto.IngredientDTO;
import com.exercice.td5.entity.Ingredient;
import com.exercice.td5.exception.ResourceNotFoundException;
import com.exercice.td5.repository.DishRepository;
import org.springframework.stereotype.Service;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DishService {

    private final DishRepository dishRepository;

    public DishService(DishRepository dishRepository) {
        this.dishRepository = dishRepository;
    }

    private IngredientDTO toIngredientDTO(Ingredient ingredient) {
        IngredientDTO dto = new IngredientDTO();
        dto.setId(ingredient.getId());
        dto.setName(ingredient.getName());
        dto.setPrice(ingredient.getPrice());
        dto.setCategory(ingredient.getCategory());
        return dto;
    }

    public List<IngredientDTO> getDishIngredientsWithFilters(
            Integer dishId, String ingredientName, Double ingredientPriceAround) {

        try {
            if (!dishRepository.existsById(dishId)) {
                throw new ResourceNotFoundException("Dish.id=" + dishId + " is not found");
            }

            List<Ingredient> ingredients = dishRepository.findIngredientsByDishIdWithFilters(
                    dishId, ingredientName, ingredientPriceAround);

            return ingredients.stream()
                    .map(this::toIngredientDTO)
                    .collect(Collectors.toList());

        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage(), e);
        }
    }
}