package com.exercice.td5.repository;

import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.time.Instant;

@Repository
public class StockMovementRepository {

    private final DataSource dataSource;

    public StockMovementRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Double getStockAtDate(Integer ingredientId, Instant date) {
        String sql = """
            SELECT COALESCE(SUM(
                CASE WHEN type::text = 'IN' THEN quantity 
                     WHEN type::text = 'OUT' THEN -quantity 
                     ELSE 0 END
            ), 0) as stock
            FROM stockmovement 
            WHERE id_ingredient = ? AND creation_datetime <= ?
            """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ingredientId);
            stmt.setTimestamp(2, Timestamp.from(date));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("stock");
                }
                return 0.0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du calcul du stock pour l'ingrédient id=" + ingredientId + " : " + e.getMessage(), e);
        }
    }
}