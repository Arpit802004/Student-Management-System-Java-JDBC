
package com.studentmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // 1. ADD STUDENT
    public boolean addStudent(Student student) throws SQLException {

        String sql = "INSERT INTO students " +
                "(name, email, phone, course, city) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection unavailable");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, student.getName());
                ps.setString(2, student.getEmail());
                ps.setString(3, student.getPhone());
                ps.setString(4, student.getCourse());
                ps.setString(5, student.getCity());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // 2. VIEW ALL STUDENTS
    public List<Student> getAllStudents() throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = "SELECT * FROM students ORDER BY student_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection unavailable");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("course"),
                        rs.getString("city")
                    );

                    students.add(student);
                }
            }
        }

        return students;
    }

    // 3. SEARCH STUDENT
    public Student getStudentById(int id) throws SQLException {

        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection unavailable");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return new Student(
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("course"),
                            rs.getString("city")
                        );
                    }
                }
            }
        }

        return null;
    }

    // 4. UPDATE STUDENT
    public boolean updateStudent(int id, Student student)
            throws SQLException {

        String sql = "UPDATE students SET name=?, email=?, " +
                     "phone=?, course=?, city=? WHERE student_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection unavailable");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, student.getName());
                ps.setString(2, student.getEmail());
                ps.setString(3, student.getPhone());
                ps.setString(4, student.getCourse());
                ps.setString(5, student.getCity());
                ps.setInt(6, id);

                return ps.executeUpdate() > 0;
            }
        }
    }

    // 5. DELETE STUDENT
    public boolean deleteStudent(int id) throws SQLException {

        String sql = "DELETE FROM students WHERE student_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection unavailable");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                return ps.executeUpdate() > 0;
            }
        }
    }
}
