package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.OrderedProduct;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderedProductDAO {
    private final Connection connection;

    public OrderedProductDAO(Connection connection) {
        this.connection = connection;
    }

    public List<OrderedProduct> getOrderedProductsByOrderId(int orderId) {
        List<OrderedProduct> orderedProducts = new ArrayList<>();
        String query = "SELECT * FROM ordered_product WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, orderId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    OrderedProduct orderedProduct = new OrderedProduct();
                    orderedProduct.setId(resultSet.getInt("id"));
                    orderedProduct.setName(resultSet.getString("name"));
                    orderedProduct.setProductId(resultSet.getInt("product_id"));
                    orderedProduct.setQuantity(resultSet.getInt("quantity"));
                    orderedProduct.setPrice((float) resultSet.getDouble("price"));

                    orderedProducts.add(orderedProduct);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return orderedProducts;
    }
}
