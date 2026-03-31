package com.exercice.td5.repository;

import com.exercice.td5.entity.Dish;
import com.exercice.td5.entity.Ingredient;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DishRepository {

    private final DataSource dataSource;

    public DishRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Dish mapRow(ResultSet rs) throws SQLException {
        Dish dish = new Dish();
        dish.setId(rs.getInt("id"));
        dish.setName(rs.getString("name"));
        dish.setDishType(rs.getString("dish_type"));
        dish.setSellingPrice(rs.getDouble("selling_price"));
        return dish;
    }

    public List<Dish> findAll() {
        String sql = "SELECT id, name, dish_type, selling_price FROM dish ORDER BY id";
        List<Dish> dishes = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Dish dish = mapRow(rs);
                dish.setIngredients(findIngredientsByDishId(dish.getId()));
                dishes.add(dish);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des plats : " + e.getMessage(), e);
        }

        return dishes;
    }

    public List<Ingredient> findIngredientsByDishId(Integer dishId) {
        String sql = """
            SELECT i.id, i.name, i.price, i.category 
            FROM ingredient i 
            JOIN dishingredient di ON i.id = di.id_ingredient 
            WHERE di.id_dish = ?
            """;
        List<Ingredient> ingredients = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, dishId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Ingredient ingredient = new Ingredient();
                    ingredient.setId(rs.getInt("id"));
                    ingredient.setName(rs.getString("name"));
                    ingredient.setPrice(rs.getDouble("price"));
                    ingredient.setCategory(rs.getString("category"));
                    ingredients.add(ingredient);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des ingrédients du plat id=" + dishId + " : " + e.getMessage(), e);
        }

        return ingredients;
    }

    public Dish findById(Integer id) {
        String sql = "SELECT id, name, dish_type, selling_price FROM dish WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Dish dish = mapRow(rs);
                    dish.setIngredients(findIngredientsByDishId(id));
                    return dish;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche du plat id=" + id + " : " + e.getMessage(), e);
        }
    }

    public boolean existsById(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dish WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
        }
    }

    public void updateDishIngredients(Integer dishId, List<Integer> ingredientIds) {
        Connection conn = null;

        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            String deleteSql = "DELETE FROM dishingredient WHERE id_dish = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, dishId);
                deleteStmt.executeUpdate();
            }

            if (ingredientIds != null && !ingredientIds.isEmpty()) {
                String insertSql = "INSERT INTO dishingredient (id_dish, id_ingredient, quantity_required, unit) VALUES (?, ?, 1.0, 'PCS')";
                for (Integer ingredientId : ingredientIds) {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setInt(1, dishId);
                        insertStmt.setInt(2, ingredientId);
                        insertStmt.executeUpdate();
                    }
                }
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            throw new RuntimeException("Erreur lors de la mise à jour des ingrédients du plat id=" + dishId + " : " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Ingredient> findIngredientsByDishIdWithFilters(
            Integer dishId, String ingredientName, Double ingredientPriceAround) throws SQLException {

        StringBuilder sql = new StringBuilder(
                "SELECT i.id, i.name, i.price, i.category " +
                        "FROM ingredient i " +
                        "JOIN dishingredient di ON i.id = di.id_ingredient " +
                        "WHERE di.id_dish = ? "
        );

        List<Object> params = new ArrayList<>();
        params.add(dishId);

        if (ingredientName != null && !ingredientName.trim().isEmpty()) {
            sql.append(" AND i.name ILIKE ? ");
            params.add("%" + ingredientName + "%");
        }

        if (ingredientPriceAround != null) {
            sql.append(" AND i.price BETWEEN ? AND ? ");
            params.add(ingredientPriceAround - 50);
            params.add(ingredientPriceAround + 50);
        }

        sql.append(" ORDER BY i.id");

        List<Ingredient> ingredients = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Ingredient ingredient = new Ingredient();
                    ingredient.setId(rs.getInt("id"));
                    ingredient.setName(rs.getString("name"));
                    ingredient.setPrice(rs.getDouble("price"));
                    ingredient.setCategory(rs.getString("category"));
                    ingredients.add(ingredient);
                }
            }
        }

        return ingredients;
    }
}