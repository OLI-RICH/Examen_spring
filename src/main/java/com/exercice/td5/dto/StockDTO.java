package com.exercice.td5.dto;

public class StockDTO {
    private String unit;
    private Double quantity;

    public StockDTO() {}
    public StockDTO(String unit, Double quantity) {
        this.unit = unit; this.quantity = quantity;
    }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }
}