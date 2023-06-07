package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.Order;
import it.polimi.tiw.project.beans.OrderedProduct;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    private Connection connection;

    public OrderDAO(Connection connection) {
        this.connection = connection;
    }

    public void insertOrderWithProducts(Order order) throws SQLException {
        String insertOrderQuery = "INSERT INTO orders (total_price, user_id, supplier_id, supplier_name, date, addr_country, addr_city, addr_cap, addr_street) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String insertOrderedProductQuery = "INSERT INTO ordered_product (id, name, product_id, quantity, price) VALUES (?, ?, ?, ?, ?)";

        // Disable auto-commit to start a transaction
        connection.setAutoCommit(false);

        try {
            // Insert the order
            PreparedStatement orderStatement = connection.prepareStatement(insertOrderQuery, PreparedStatement.RETURN_GENERATED_KEYS);
            orderStatement.setDouble(1, order.getTotalPrice());
            orderStatement.setInt(2, order.getUserId());
            orderStatement.setInt(3, order.getSupplierId());
            orderStatement.setString(4, order.getSupplierName());
            orderStatement.setDate(5, order.getDate());
            orderStatement.setString(6, order.getAddrCountry());
            orderStatement.setString(7, order.getAddrCity());
            orderStatement.setInt(8, order.getAddrCap());
            orderStatement.setString(9, order.getAddrStreet());

            // Execute the query and retrieve the generated order ID
            orderStatement.executeUpdate();
            int orderId;
            try (ResultSet generatedKeys = orderStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    orderId = generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Failed to retrieve the generated order ID.");
                }
            }

            // Insert the ordered products
            List<OrderedProduct> products = order.getProducts();
            PreparedStatement productStatement = connection.prepareStatement(insertOrderedProductQuery);
            for (OrderedProduct product : products) {
                productStatement.setInt(1, orderId);
                productStatement.setString(2, product.getName());
                productStatement.setInt(3, product.getProductId());
                productStatement.setInt(4, product.getQuantity());
                productStatement.setDouble(5, product.getPrice());
                productStatement.addBatch();
            }

            // Execute the batch insertion for ordered products
            productStatement.executeBatch();

            // Commit the transaction
            connection.commit();
        } catch (SQLException e) {
            // Rollback the transaction in case of an error
            connection.rollback();
            throw e;
        } finally {
            // Restore auto-commit to its default state
            connection.setAutoCommit(true);
        }
    }

    public List<Order> findOrdersByUser(int userId) throws SQLException {
        String query = "SELECT * FROM orders WHERE user_id = ? ORDER BY date DESC, id DESC";
        List<Order> orders = new ArrayList<>();
        connection.setAutoCommit(false);

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Order order = new Order();
                    order.setId(resultSet.getInt("id"));
                    order.setTotalPrice(resultSet.getDouble("total_price"));
                    order.setUserId(resultSet.getInt("user_id"));
                    order.setSupplierId(resultSet.getInt("supplier_id"));
                    order.setSupplierName(resultSet.getString("supplier_name"));
                    order.setDate(resultSet.getDate("date"));
                    order.setAddrCountry(resultSet.getString("addr_country"));
                    order.setAddrCity(resultSet.getString("addr_city"));
                    order.setAddrCap(resultSet.getInt("addr_cap"));
                    order.setAddrStreet(resultSet.getString("addr_street"));

                    orders.add(order);
                }
            } catch (Exception e) {
                connection.setAutoCommit(true);
                throw new SQLException("Failed to retrieve orders by user.", e);
            }
        }
        connection.setAutoCommit(true);

        OrderedProductDAO orderedProductDAO = new OrderedProductDAO(connection);
        for (Order order : orders) {
            List<OrderedProduct> orderedProducts = orderedProductDAO.getOrderedProductsByOrderId(order.getId());
            order.setProducts(orderedProducts);
        }
        return orders;
    }
}
