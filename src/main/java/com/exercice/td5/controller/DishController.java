package com.exercice.td5.controller;

import com.exercice.td5.dto.IngredientDTO;
import com.exercice.td5.service.DishService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/dishes")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @GetMapping("/{id}/ingredients")
    public ResponseEntity<List<IngredientDTO>> getDishIngredients(
            @PathVariable Integer id,
            @RequestParam(value = "ingredientName", required = false) String ingredientName,
            @RequestParam(value = "ingredientPriceAround", required = false) Double ingredientPriceAround) {

        List<IngredientDTO> ingredients = dishService.getDishIngredientsWithFilters(
                id, ingredientName, ingredientPriceAround);

        return ResponseEntity.ok(ingredients);
    }
}