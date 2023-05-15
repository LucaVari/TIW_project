package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.ShipPolicy;
import it.polimi.tiw.project.beans.User;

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

    public List<ShipPolicy> getShipPolicyBySupId(int supId) throws SQLException {
        String query = "SELECT * FROM ship_policy WHERE supplier_id = ?";
        try (PreparedStatement pstatement = con.prepareStatement(query);) {
            pstatement.setInt(1, supId);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst()) // no results, credential check failed
                    return null;
                else {
                    List<ShipPolicy> shipPolicies = new ArrayList<>();
                    ShipPolicy shipPolicy;
                    while (result.next()) {
                        shipPolicy = new ShipPolicy();
                        shipPolicy.setSupplier_id(result.getInt("supplier_id"));
                        shipPolicy.setMax(result.getInt("max"));
                        shipPolicy.setMin(result.getInt("min"));
                        shipPolicy.setPrice(result.getDouble("price"));
                        shipPolicies.add(shipPolicy);
                    }
                    return shipPolicies;
                }
            }
        }
    }
}

