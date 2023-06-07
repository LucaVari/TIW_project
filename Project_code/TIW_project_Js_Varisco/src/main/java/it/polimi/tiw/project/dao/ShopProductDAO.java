package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.Product;
import it.polimi.tiw.project.beans.ShopProduct;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ShopProductDAO{
    private Connection con;

    public ShopProductDAO(Connection connection) {
        this.con = connection;
    }

    //get a list of products from the db, given a word to search
    public List<ShopProduct> getShopProductsByKeyWordsOrderByMinSellPrice(String words) throws SQLException {
        List<ShopProduct> shopProducts = new ArrayList<>();
        String query = "SELECT p.*, sp.sell_price AS best_offer_sell_price, sp.list_price AS list_price\n" +
                "FROM product p\n" +
                "JOIN shop_product sp ON p.id = sp.product_id\n" +
                "JOIN (\n" +
                "  SELECT product_id, MIN(sell_price) AS min_sell_price\n" +
                "  FROM shop_product\n" +
                "  GROUP BY product_id\n" +
                ") AS best_sp ON sp.product_id = best_sp.product_id AND sp.sell_price = best_sp.min_sell_price\n" +
                "WHERE p.name LIKE ? OR p.description LIKE ?\n" +
                "ORDER BY sell_price ASC";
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
                    product.setId(result.getInt("p.id"));
                    product.setName(result.getString("p.name"));
                    product.setDescription(result.getString("p.description"));
                    byte[] imgData = result.getBytes("p.image");
                    String encodedImg = Base64.getEncoder().encodeToString(imgData);
                    product.setImage(encodedImg);

                    ShopProduct shopProduct = new ShopProduct();
                    shopProduct.setProduct(product);
                    shopProduct.setSell_price(result.getDouble("best_offer_sell_price"));
                    shopProduct.setList_price(result.getDouble("list_price"));
                    shopProducts.add(shopProduct);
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
        return shopProducts;
    }

    //get a list of 5 products from the db, ordered by the bigger difference between sell_price and list_price
    public List<ShopProduct> getShopProductsOrderByDiscount() throws SQLException {
        List<ShopProduct> shopProducts = new ArrayList<>();
        String query = "SELECT p.*, sp.sell_price AS best_offer_sell_price, sp.list_price AS list_price\n" +
                "FROM product p\n" +
                "JOIN shop_product sp ON p.id = sp.product_id\n" +
                "JOIN (\n" +
                "  SELECT product_id, MIN(sell_price) AS min_sell_price\n" +
                "  FROM shop_product\n" +
                "  GROUP BY product_id\n" +
                ") AS best_sp ON sp.product_id = best_sp.product_id AND sp.sell_price = best_sp.min_sell_price\n" +
                "ORDER BY (sp.list_price - sp.sell_price) DESC\n" +
                "LIMIT ?";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        try{
            pstatement = con.prepareStatement(query);
            pstatement.setInt(1, 5);
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                while (result.next()) {
                    Product product = new Product();
                    product.setId(result.getInt("p.id"));
                    product.setName(result.getString("p.name"));
                    product.setDescription(result.getString("p.description"));
                    byte[] imgData = result.getBytes("p.image");
                    String encodedImg = Base64.getEncoder().encodeToString(imgData);
                    product.setImage(encodedImg);

                    ShopProduct shopProduct = new ShopProduct();
                    shopProduct.setProduct(product);
                    shopProduct.setSell_price(result.getDouble("best_offer_sell_price"));
                    shopProduct.setList_price(result.getDouble("list_price"));
                    shopProducts.add(shopProduct);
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
        return shopProducts;
    }

    public List<ShopProduct> getShopProductsOrderByDiscount(String defaultCategory) throws SQLException {
        List<ShopProduct> shopProducts = new ArrayList<>();
        String query = "SELECT p.*, sp.sell_price AS best_offer_sell_price, sp.list_price AS list_price\n" +
                "FROM product p\n" +
                "JOIN shop_product sp ON p.id = sp.product_id\n" +
                "JOIN (\n" +
                "  SELECT product_id, MIN(sell_price) AS min_sell_price\n" +
                "  FROM shop_product\n" +
                "  GROUP BY product_id\n" +
                ") AS best_sp ON sp.product_id = best_sp.product_id AND sp.sell_price = best_sp.min_sell_price\n" +
                "JOIN category c ON p.category_id = c.id\n" +
                "WHERE c.name = ?\n" +
                "ORDER BY (sp.list_price - sp.sell_price) DESC\n" +
                "LIMIT ?";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        try{
            pstatement = con.prepareStatement(query);
            pstatement.setString(1, defaultCategory);
            pstatement.setInt(2, 5);
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                while (result.next()) {
                    Product product = new Product();
                    product.setId(result.getInt("p.id"));
                    product.setName(result.getString("p.name"));
                    product.setDescription(result.getString("p.description"));
                    byte[] imgData = result.getBytes("p.image");
                    String encodedImg = Base64.getEncoder().encodeToString(imgData);
                    product.setImage(encodedImg);

                    ShopProduct shopProduct = new ShopProduct();
                    shopProduct.setProduct(product);
                    shopProduct.setSell_price(result.getDouble("best_offer_sell_price"));
                    shopProduct.setList_price(result.getDouble("list_price"));
                    shopProducts.add(shopProduct);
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
        return shopProducts;
    }

    //get the cheapest option for a product from the db, given its id
    public ShopProduct getShopProductByIdMinSellPrice(int id) throws SQLException {
        ShopProduct shopProduct = null;
        String query = "SELECT p.*, sp.sell_price AS best_offer_sell_price, sp.list_price AS list_price\n" +
                "FROM product p\n" +
                "JOIN shop_product sp ON p.id = sp.product_id\n" +
                "JOIN (\n" +
                "  SELECT product_id, MIN(sell_price) AS min_sell_price\n" +
                "  FROM shop_product\n" +
                "  GROUP BY product_id\n" +
                ") AS best_sp ON sp.product_id = best_sp.product_id AND sp.sell_price = best_sp.min_sell_price\n" +
                "WHERE p.id = ?";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        try{
            pstatement = con.prepareStatement(query);
            pstatement.setInt(1, id);
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                while (result.next()) {
                    Product product = new Product();
                    product.setId(result.getInt("p.id"));
                    product.setName(result.getString("p.name"));
                    product.setDescription(result.getString("p.description"));
                    byte[] imgData = result.getBytes("p.image");
                    String encodedImg = Base64.getEncoder().encodeToString(imgData);
                    product.setImage(encodedImg);

                    shopProduct = new ShopProduct();
                    shopProduct.setProduct(product);
                    shopProduct.setSell_price(result.getDouble("best_offer_sell_price"));
                    shopProduct.setList_price(result.getDouble("list_price"));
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
        return shopProduct;
    }

    //given the product_id, get all the supplier that sell it and the relative sell price and list price
    public List<ShopProduct> getAllSupplier (int productId) throws SQLException{
        List<ShopProduct> shopProducts = new ArrayList<>();
        String query = "SELECT * FROM shop_product WHERE product_id LIKE ? ORDER BY sell_price ASC";
        ResultSet result = null;
        PreparedStatement pstatement = null;

        try{
            pstatement = con.prepareStatement(query);
            pstatement.setInt(1, productId);
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                SupplierDAO sup = new SupplierDAO(con);
                while (result.next()) {
                    ShopProduct shopProduct = new ShopProduct();
                    shopProduct.setSupplier(sup.getSupplierById(result.getInt("supplier_id")));
                    shopProduct.setSell_price(result.getDouble("sell_price"));
                    shopProduct.setList_price(result.getDouble("list_price"));
                    shopProducts.add(shopProduct);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                result.close();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
            try {
                pstatement.close();
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
        return shopProducts;
    }


    public ShopProduct getShopProductById(int prodId, int supId) throws SQLException{
        ShopProduct shopProduct = null;
        String query = "SELECT * FROM shop_product WHERE product_id LIKE ? AND supplier_id LIKE ?";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        try{
            pstatement = con.prepareStatement(query);
            pstatement.setInt(1, prodId);
            pstatement.setInt(2, supId);
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                while (result.next()) {
                    shopProduct = new ShopProduct();
                    shopProduct.setSell_price(result.getDouble("sell_price"));
                    shopProduct.setList_price(result.getDouble("list_price"));
                    ProductDAO prod = new ProductDAO(con);
                    Product product = new Product();
                    product = prod.getProductById(prodId);
                    shopProduct.setProduct(product);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                result.close();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
            try {
                pstatement.close();
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
        return shopProduct;
    }
}
