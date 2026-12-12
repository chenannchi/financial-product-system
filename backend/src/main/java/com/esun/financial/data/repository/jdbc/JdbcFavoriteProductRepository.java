package com.esun.financial.data.repository.jdbc;

import com.esun.financial.data.model.FavoriteProductRecord;
import com.esun.financial.data.repository.FavoriteProductRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JdbcFavoriteProductRepository implements FavoriteProductRepository {

    private static final String GET_FAVORITE_PRODUCTS_CALL =
            "{call sp_get_favorite_products(?)}";

    private final JdbcTemplate jdbcTemplate;

    public JdbcFavoriteProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<FavoriteProductRecord> findByUserId(String userId) {
        return jdbcTemplate.query(
                connection -> {
                    CallableStatement statement = connection.prepareCall(GET_FAVORITE_PRODUCTS_CALL);
                    statement.setString(1, userId);
                    return statement;
                },
                (ResultSetExtractor<List<FavoriteProductRecord>>) resultSet -> {
                    List<FavoriteProductRecord> products = new ArrayList<>();
                    while (resultSet.next()) {
                        products.add(mapRow(resultSet));
                    }
                    return List.copyOf(products);
                }
        );
    }

    private FavoriteProductRecord mapRow(ResultSet resultSet) throws SQLException {
        return new FavoriteProductRecord(
                resultSet.getString("ProductName"),
                resultSet.getString("PlannedDebitAccount"),
                resultSet.getBigDecimal("TotalFee"),
                resultSet.getBigDecimal("TotalAmount"),
                resultSet.getString("DebitAccount"),
                resultSet.getString("Email")
        );
    }
}
