package it.polimi.tiw.project.dao;

import it.polimi.tiw.project.beans.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CategoryDAO {
    private Connection con;

    public CategoryDAO(Connection connection) {
        this.con = connection;
    }

    public Category getCategoryById(int categoryId) throws SQLException {
        String query = "SELECT * FROM category WHERE id = ?";
        try (PreparedStatement pstatement = con.prepareStatement(query);) {
            pstatement.setInt(1, categoryId);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst()) // no results
                    return null;
                else {
                    result.next();
                    Category category = new Category();
                    category.setId(result.getInt("id"));
                    category.setName(result.getString("name"));
                    return category;
                }
            }
        }
    }

}
