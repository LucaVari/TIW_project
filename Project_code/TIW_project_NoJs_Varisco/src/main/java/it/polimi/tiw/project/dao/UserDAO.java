package it.polimi.tiw.project.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import it.polimi.tiw.project.beans.User;

public class UserDAO {
    private Connection con;

    public UserDAO(Connection connection) {
        this.con = connection;
    }

    public User checkCredentials(String mail, String pwd) throws SQLException {
        String query = "SELECT  id, mail, name, surname, password, addr_country, addr_city, addr_cap, addr_street FROM user  WHERE mail = ? AND password =?";
        try (PreparedStatement pstatement = con.prepareStatement(query);) {
            pstatement.setString(1, mail);
            pstatement.setString(2, pwd);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst()) // no results, credential check failed
                    return null;
                else {
                    result.next();
                    User user = new User();
                    user.setId(result.getInt("id"));
                    user.setMail(result.getString("mail"));
                    user.setName(result.getString("name"));
                    user.setSurname(result.getString("surname"));
                    user.setAddr_country(result.getString("addr_country"));
                    user.setAddr_city(result.getString("addr_city"));
                    user.setAddr_cap(result.getString("addr_cap"));
                    user.setAddr_street(result.getString("addr_street"));
                    return user;
                }
            }
        }
    }
}
