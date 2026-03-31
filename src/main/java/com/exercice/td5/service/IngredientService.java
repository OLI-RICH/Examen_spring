package com.exercice.td5.service;

import com.exercice.td5.dto.IngredientDTO;
import com.exercice.td5.dto.StockDTO;
import com.exercice.td5.entity.Ingredient;
import com.exercice.td5.exception.ResourceNotFoundException;
import com.exercice.td5.repository.IngredientRepository;
import com.exercice.td5.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final StockMovementRepository stockMovementRepository;

    public IngredientService(IngredientRepository ingredientRepository, StockMovementRepository stockMovementRepository) {
        this.ingredientRepository = ingredientRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    private IngredientDTO toDTO(Ingredient ingredient) {
        return new IngredientDTO(ingredient.getId(), ingredient.getName(), ingredient.getPrice(), ingredient.getCategory());
    }

    public List<IngredientDTO> getAllIngredients() {
        return ingredientRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public IngredientDTO getIngredientById(Integer id) {
        if (!ingredientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ingredient.id=" + id + " is not found");
        }
        return toDTO(ingredientRepository.findById(id));
    }

    public StockDTO getStockAtDate(Integer id, Instant at, String unit) {
        if (!ingredientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ingredient.id=" + id + " is not found");
        }
        if (at == null || unit == null) {
            throw new IllegalArgumentException("Either mandatory query parameter 'at' or 'unit' is not provided.");
        }
        Double stock = stockMovementRepository.getStockAtDate(id, at);
        return new StockDTO(unit, stock);
    }
}