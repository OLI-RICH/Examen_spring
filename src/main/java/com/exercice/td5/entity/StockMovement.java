package com.exercice.td5.entity;

import java.time.Instant;

public class StockMovement {
    private Integer id;
    private Integer ingredientId;
    private Double quantity;
    private String type;
    private String unit;
    private Instant creationDatetime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getIngredientId() { return ingredientId; }
    public void setIngredientId(Integer ingredientId) { this.ingredientId = ingredientId; }
    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Instant getCreationDatetime() { return creationDatetime; }
    public void setCreationDatetime(Instant creationDatetime) { this.creationDatetime = creationDatetime; }
}