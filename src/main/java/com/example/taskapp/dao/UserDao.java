package com.example.taskapp.dao;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.taskapp.model.User;

@Repository
public class UserDao {
    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        List<User> list = jdbcTemplate.query(sql, (rs, rowNum) -> {
            return new User(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("password")
            );
        }, email);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    public int addUser(String name, String email, String password) {
        String sql = "INSERT INTO users (name,email,password) VALUES (?,?,?)";
        return jdbcTemplate.update(sql, name, email, password);
    }

    public int updateUser(int id, String name, String email, String password) {
        String sql = "UPDATE users SET name = ?, email = ?, password = ? WHERE id = ?";
        return jdbcTemplate.update(sql, name, email, password, id);
    }
}
