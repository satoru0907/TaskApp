package com.example.taskapp.dao;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.taskapp.model.Assignment;

@Repository
public class AssignmentDao {

    private final JdbcTemplate jdbcTemplate;

    public AssignmentDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Assignment> findAll() {
        String sql = "SELECT id, course_name, title, description, deadline, submitted FROM assignments";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Assignment(
            rs.getInt("id"),
            rs.getString("course_name"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getTimestamp("deadline").toLocalDateTime(),
            rs.getBoolean("submitted")
        ));
    }
}
