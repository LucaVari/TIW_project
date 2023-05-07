package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.ShipPolicy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ShipPolicyDAO {
    private Connection con;

    public ShipPolicyDAO(Connection connection) {
        this.con = connection;
    }

    public List<ShipPolicy> getShipPoliciesBySuppId(int supplierId) throws SQLException {
        String query = "SELECT * FROM ship_policy WHERE supplier_id = ?";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        ShipPolicy shipPolicy = null;
        List<ShipPolicy> shipPolicies = new ArrayList<>();

        try {
            pstatement = con.prepareStatement(query);
            pstatement.setInt(1, supplierId);
            result = pstatement.executeQuery();
            if (!result.isBeforeFirst()) // no results
                return null;
            else {
                result.next();

                shipPolicy = new ShipPolicy();
                shipPolicy.setSupplier_id(result.getInt("supplier_id"));
                shipPolicy.setMax(result.getInt("max"));
                shipPolicy.setMin(result.getInt("min"));
                shipPolicy.setPrice(result.getDouble("price"));

                shipPolicies.add(shipPolicy);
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
        return shipPolicies;
    }
}
