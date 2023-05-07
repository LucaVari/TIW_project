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


    public List<ShopProduct> getProductsByProductId(int id) throws SQLException {
        List<ShopProduct> shopProducts = new ArrayList<>();
        String query = "SELECT * FROM shop_product WHERE product_id = ? ORDER BY sell_price ASC";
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
                    ShopProduct shopProduct = new ShopProduct();
                    shopProduct.setProduct_id(result.getInt("product_id"));
                    shopProduct.setSupplier_id(result.getInt("supplier_id"));
                    shopProduct.setSell_price(result.getDouble("sell_price"));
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

    public ShopProduct getCheapestProductByProductId(int id) throws SQLException {
        String query = "SELECT * FROM shop_product WHERE product_id = ? AND sell_price = (SELECT MIN(sell_price) FROM shop_product where product_id = ?)\n";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        ShopProduct shopProduct = null;
        try {
            pstatement = con.prepareStatement(query);
            pstatement.setInt(1, id);
            pstatement.setInt(2, id);
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                while (result.next()) {
                    shopProduct = new ShopProduct();
                    shopProduct.setProduct_id(result.getInt("product_id"));
                    shopProduct.setSupplier_id(result.getInt("supplier_id"));
                    shopProduct.setSell_price(result.getDouble("sell_price"));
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

}
