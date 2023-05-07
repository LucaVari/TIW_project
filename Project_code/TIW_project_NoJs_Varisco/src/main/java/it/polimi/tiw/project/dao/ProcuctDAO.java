package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ProcuctDAO {
    private Connection con;

    public ProcuctDAO(Connection connection) {
        this.con = connection;
    }

    public Product getProductById(int productId) throws SQLException {
        String query = "SELECT * FROM product WHERE id = ?";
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
                product.setId(result.getInt("id"));
                product.setName(result.getString("name"));
                product.setDescription(result.getString("description"));

                byte[] imgData = result.getBytes("image");
                String encodedImg = Base64.getEncoder().encodeToString(imgData);
                product.setImage(encodedImg);

                product.setCategory_id(result.getInt("category_id"));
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
        try{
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

                    product.setCategory_id(result.getInt("category_id"));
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

    public List<Product> getProductsByKeyWordsOrderByMinSellPrice(String words) throws SQLException {
        List<Product> products = new ArrayList<>();
        String query = "SELECT p.id, p.name, p.description, p.image, p.category_id, sp.sell_price\n" +
                "FROM product p\n" +
                "INNER JOIN (\n" +
                "    SELECT product_id, MIN(sell_price) AS sell_price\n" +
                "    FROM shop_product\n" +
                "    GROUP BY product_id\n" +
                ") sp ON p.id = sp.product_id\n" +
                "    WHERE name LIKE CONCAT(\"%\", ?, \"%\") OR description LIKE CONCAT(\"%\", ?, \"%\")\n" +
                "    ORDER BY sell_price ASC, name";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        try{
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

                    product.setCategory_id(result.getInt("category_id"));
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
