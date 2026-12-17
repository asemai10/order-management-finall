package com.example.demo.repository;

import com.example.demo.model.Order;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    List<Order> findAll();
    Optional<Order> findById(Long id);
    Order save(Order order);
    int update(Long id, Order order);
    int updateStatus(Long id, String status);
    int deleteById(Long id);

    @Repository
    class JdbcOrderRepository implements OrderRepository {

        private final JdbcTemplate jdbcTemplate;
        private final BeanPropertyRowMapper<Order> rowMapper = new BeanPropertyRowMapper<>(Order.class);

        public JdbcOrderRepository(JdbcTemplate jdbcTemplate) {
            this.jdbcTemplate = jdbcTemplate;
        }

        @Override
        public List<Order> findAll() {
            String sql = "SELECT ID, CUSTOMER_NAME, PRODUCT_NAME, TOTAL_AMOUNT, STATUS FROM ORDERS ORDER BY ID ASC";
            return jdbcTemplate.query(sql, rowMapper);
        }

        @Override
        public Optional<Order> findById(Long id) {
            String sql = "SELECT ID, CUSTOMER_NAME, PRODUCT_NAME, TOTAL_AMOUNT, STATUS FROM ORDERS WHERE ID = ?";
            List<Order> results = jdbcTemplate.query(sql, rowMapper, id);
            return results.stream().findFirst();
        }

        @Override
        public Order save(Order order) {
            String sql = "INSERT INTO ORDERS (CUSTOMER_NAME, PRODUCT_NAME, TOTAL_AMOUNT, STATUS) VALUES (?, ?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, order.getCustomerName());
                ps.setString(2, order.getProductName());
                ps.setDouble(3, order.getTotalAmount());
                ps.setString(4, order.getStatus());
                return ps;
            }, keyHolder);

            if (keyHolder.getKey() != null) {
                order.setId(keyHolder.getKey().longValue());
            }
            return order;
        }

        @Override
        public int update(Long id, Order order) {
            String sql = "UPDATE ORDERS SET CUSTOMER_NAME = ?, PRODUCT_NAME = ?, TOTAL_AMOUNT = ?, STATUS = ? WHERE ID = ?";
            return jdbcTemplate.update(
                    sql,
                    order.getCustomerName(),
                    order.getProductName(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    id
            );
        }

        @Override
        public int updateStatus(Long id, String status) {
            String sql = "UPDATE ORDERS SET STATUS = ? WHERE ID = ?";
            return jdbcTemplate.update(sql, status, id);
        }

        @Override
        public int deleteById(Long id) {
            String sql = "DELETE FROM ORDERS WHERE ID = ?";
            return jdbcTemplate.update(sql, id);
        }
    }
}
