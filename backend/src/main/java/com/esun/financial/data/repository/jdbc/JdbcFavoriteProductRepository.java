package com.esun.financial.data.repository.jdbc;

import com.esun.financial.data.model.FavoriteProductRecord;
import com.esun.financial.data.model.AddedFavoriteProductRecord;
import com.esun.financial.data.model.UpdatedFavoriteProductRecord;
import com.esun.financial.data.repository.FavoriteProductRepository;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JdbcFavoriteProductRepository implements FavoriteProductRepository {

    private static final String GET_FAVORITE_PRODUCTS_CALL =
            "{call sp_get_favorite_products(?)}";
    private static final String ADD_FAVORITE_PRODUCT_CALL =
            "{call sp_add_favorite_product(?, ?, ?, ?, ?, ?)}";
    private static final String UPDATE_FAVORITE_PRODUCT_CALL =
            "{call sp_update_favorite_product(?, ?, ?, ?, ?, ?, ?)}";
    private static final String DELETE_FAVORITE_PRODUCT_CALL =
            "{call sp_delete_favorite_product(?, ?)}";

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

    @Override
    public AddedFavoriteProductRecord addFavoriteProduct(
            String userId,
            String productName,
            BigDecimal price,
            BigDecimal feeRate,
            Integer purchaseQuantity,
            String account
    ) {
        return jdbcTemplate.execute(
                connection -> {
                    CallableStatement statement = connection.prepareCall(ADD_FAVORITE_PRODUCT_CALL);
                    statement.setString(1, userId);
                    statement.setString(2, productName);
                    statement.setBigDecimal(3, price);
                    statement.setBigDecimal(4, feeRate);
                    statement.setInt(5, purchaseQuantity);
                    statement.setString(6, account);
                    return statement;
                },
                (CallableStatementCallback<AddedFavoriteProductRecord>) statement -> {
                    boolean hasResultSet = statement.execute();
                    while (true) {
                        if (hasResultSet) {
                            try (ResultSet resultSet = statement.getResultSet()) {
                                if (resultSet != null && resultSet.next()) {
                                    return new AddedFavoriteProductRecord(
                                            resultSet.getLong("SN"),
                                            resultSet.getLong("ProductNo"),
                                            resultSet.getString("UserID"),
                                            resultSet.getString("ProductName"),
                                            resultSet.getBigDecimal("TotalFee"),
                                            resultSet.getBigDecimal("TotalAmount")
                                    );
                                }
                            }
                        } else if (statement.getUpdateCount() == -1) {
                            break;
                        }
                        hasResultSet = statement.getMoreResults();
                    }
                    throw new EmptyResultDataAccessException(1);
                }
        );
    }

    @Override
    public UpdatedFavoriteProductRecord updateFavoriteProduct(
            Long sn,
            String userId,
            String productName,
            BigDecimal price,
            BigDecimal feeRate,
            Integer purchaseQuantity,
            String account
    ) {
        return jdbcTemplate.execute(
                connection -> {
                    CallableStatement statement = connection.prepareCall(UPDATE_FAVORITE_PRODUCT_CALL);
                    statement.setLong(1, sn);
                    statement.setString(2, userId);
                    statement.setString(3, productName);
                    statement.setBigDecimal(4, price);
                    statement.setBigDecimal(5, feeRate);
                    statement.setInt(6, purchaseQuantity);
                    statement.setString(7, account);
                    return statement;
                },
                (CallableStatementCallback<UpdatedFavoriteProductRecord>) statement -> {
                    boolean hasResultSet = statement.execute();
                    while (true) {
                        if (hasResultSet) {
                            try (ResultSet resultSet = statement.getResultSet()) {
                                if (resultSet != null && resultSet.next()) {
                                    return new UpdatedFavoriteProductRecord(
                                            resultSet.getLong("SN"),
                                            resultSet.getString("UserID"),
                                            resultSet.getLong("ProductNo"),
                                            resultSet.getString("ProductName"),
                                            resultSet.getBigDecimal("Price"),
                                            resultSet.getBigDecimal("FeeRate"),
                                            resultSet.getInt("PurchaseQuantity"),
                                            resultSet.getString("Account"),
                                            resultSet.getBigDecimal("TotalFee"),
                                            resultSet.getBigDecimal("TotalAmount")
                                    );
                                }
                            }
                        } else if (statement.getUpdateCount() == -1) {
                            break;
                        }
                        hasResultSet = statement.getMoreResults();
                    }
                    throw new EmptyResultDataAccessException(1);
                }
        );
    }

    @Override
    public void deleteFavoriteProduct(Long sn, String userId) {
        jdbcTemplate.execute(
                connection -> {
                    CallableStatement statement = connection.prepareCall(DELETE_FAVORITE_PRODUCT_CALL);
                    statement.setLong(1, sn);
                    statement.setString(2, userId);
                    return statement;
                },
                (CallableStatementCallback<Void>) statement -> {
                    boolean hasResultSet = statement.execute();
                    while (true) {
                        if (hasResultSet) {
                            try (ResultSet resultSet = statement.getResultSet()) {
                                if (resultSet != null) {
                                    while (resultSet.next()) {
                                        // Consume the Stored Procedure response before closing the statement.
                                    }
                                }
                            }
                        } else if (statement.getUpdateCount() == -1) {
                            break;
                        }
                        hasResultSet = statement.getMoreResults();
                    }
                    return null;
                }
        );
    }

    private FavoriteProductRecord mapRow(ResultSet resultSet) throws SQLException {
        return new FavoriteProductRecord(
                resultSet.getLong("SN"),
                resultSet.getString("ProductName"),
                resultSet.getBigDecimal("Price"),
                resultSet.getBigDecimal("FeeRate"),
                resultSet.getString("PlannedDebitAccount"),
                resultSet.getInt("PurchaseQuantity"),
                resultSet.getBigDecimal("TotalFee"),
                resultSet.getBigDecimal("TotalAmount"),
                resultSet.getString("DebitAccount"),
                resultSet.getString("Email")
        );
    }
}
