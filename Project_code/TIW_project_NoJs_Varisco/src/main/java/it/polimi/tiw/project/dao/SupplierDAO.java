package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.Supplier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SupplierDAO {

    private Connection con;

    public SupplierDAO(Connection connection) {
        this.con = connection;
    }
    public Supplier getSupplierById(int supplierID) throws SQLException {
        String query = "SELECT * FROM supplier WHERE id = ?";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        Supplier supplier = null;
        try {
            pstatement = con.prepareStatement(query);
            pstatement.setInt(1, supplierID);
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                result.next();
                supplier = new Supplier();
                supplier.setId(result.getInt("id"));
                supplier.setName(result.getString("name"));
                supplier.setRating(result.getInt("rating"));
                supplier.setFree_ship(result.getDouble("free_ship"));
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
        return supplier;
    }
}
