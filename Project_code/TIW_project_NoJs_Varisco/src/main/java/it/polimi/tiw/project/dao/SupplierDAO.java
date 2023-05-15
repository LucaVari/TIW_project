package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.ShipPolicy;
import it.polimi.tiw.project.beans.Supplier;
import it.polimi.tiw.project.beans.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class SupplierDAO {

    private Connection con;

    public SupplierDAO(Connection connection) {
        this.con = connection;
    }

    public Supplier getSupplierById(int id) throws SQLException {
        String query = "SELECT * FROM supplier WHERE id = ?";
        try (PreparedStatement pstatement = con.prepareStatement(query);) {
            pstatement.setInt(1, id);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst()) // no results, credential check failed
                    return null;
                else {
                    result.next();
                    Supplier supplier = new Supplier();
                    supplier.setId(result.getInt("id"));
                    supplier.setName(result.getString("name"));
                    supplier.setRating(result.getInt("rating"));
                    supplier.setFree_ship(result.getDouble("free_ship"));
                    ShipPolicyDAO shPol = new ShipPolicyDAO(con);
                    List<ShipPolicy> shipPolicies = shPol.getShipPolicyBySupId(id);
                    supplier.setShipPolicies(shipPolicies);
                    return supplier;
                }
            }
        }

    }
}

