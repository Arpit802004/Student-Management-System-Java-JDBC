
package com.studentmanagement;

import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDAO {

    public boolean adminExists() throws SQLException {

        String sql = "SELECT COUNT(*) FROM admin_users";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database unavailable");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void createAdmin(String username, char[] password)
            throws SQLException, GeneralSecurityException {

        String salt = PasswordUtil.generateSalt();

        String hash = PasswordUtil.hashPassword(password, salt);

        String sql = "INSERT INTO admin_users " +
                "(username, password_hash, password_salt) " +
                "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database unavailable");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, hash);
                ps.setString(3, salt);

                ps.executeUpdate();
            }
        }
    }

    public boolean authenticate(String username, char[] password)
            throws SQLException, GeneralSecurityException {

        String sql = "SELECT password_hash, password_salt " +
                     "FROM admin_users WHERE username = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database unavailable");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String hash = rs.getString("password_hash");
                        String salt = rs.getString("password_salt");

                        return PasswordUtil.verifyPassword(
                            password, salt, hash
                        );
                    }
                }
            }
        }

        return false;
    }
}
