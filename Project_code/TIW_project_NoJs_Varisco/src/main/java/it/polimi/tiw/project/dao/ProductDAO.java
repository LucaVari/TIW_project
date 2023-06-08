package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ProductDAO {
    private final Connection con;

    public ProductDAO(Connection connection) {
        this.con = connection;
    }

    public Product getProductById(int productId) throws SQLException {
        String query = "SELECT p.id,p.name,p.description,p.image,c.name FROM product AS p JOIN category AS c on p.category_id = c.id WHERE p.id = ?";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        Product product = null;
        try {
            pstatement = con.prepareStatement(query);
            pstatement.setInt(1, productId);
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                result.next();
                product = new Product();
                product.setId(result.getInt("p.id"));
                product.setName(result.getString("p.name"));
                product.setDescription(result.getString("p.description"));

                byte[] imgData = result.getBytes("p.image");
                String encodedImg = Base64.getEncoder().encodeToString(imgData);
                product.setImage(encodedImg);

                product.setCategory_id(result.getString("c.name"));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                result.close();
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                pstatement.close();
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
        return product;
    }

    public List<Product> getProductsByKeyWords(String words) throws SQLException {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM product WHERE name LIKE CONCAT(\"%\", ?, \"%\") OR description LIKE CONCAT(\"%\", ?, \"%\") ORDER BY name";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        try {
            pstatement = con.prepareStatement(query);
            pstatement.setString(1, "%" + words + "%");
            pstatement.setString(2, "%" + words + "%");
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                while (result.next()) {
                    Product product = new Product();
                    product.setId(result.getInt("id"));
                    product.setName(result.getString("name"));
                    product.setDescription(result.getString("description"));

                    byte[] imgData = result.getBytes("image");
                    String encodedImg = Base64.getEncoder().encodeToString(imgData);
                    product.setImage(encodedImg);
                    products.add(product);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException(e);
        } finally {
            try {
                result.close();
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                pstatement.close();
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
        return products;
    }


}