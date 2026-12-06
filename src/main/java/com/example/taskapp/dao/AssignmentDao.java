package com.example.taskapp.dao;

import java.time.LocalDateTime;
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

    public List<Assignment> getAssignments(int userId) {
        String sql = "SELECT * FROM assignments WHERE user_id = ? ORDER BY deadline";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            return new Assignment(
                rs.getInt("id"),
                rs.getString("course_name"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getTimestamp("deadline").toLocalDateTime(),
                rs.getBoolean("submitted")
            );
        }, userId);
    }

    public int addAssignment(int userId, String courseName, String title, String description, LocalDateTime deadline) {
        String sql = "INSERT INTO assignments (user_id,course_name,title,description,deadline,submitted) VALUES (?,?,?,?,?,FALSE)";
        return jdbcTemplate.update(sql, userId, courseName, title, description, deadline);
    }

    public int updateStatus(int id, int userId, boolean submitted) {
        String sql = "UPDATE assignments SET submitted = ? WHERE id = ? AND user_id = ?";
        return jdbcTemplate.update(sql, submitted, id, userId);
    }

    public int deleteAssignment(int id, int userId) {
        String sql = "DELETE FROM assignments WHERE id = ? AND user_id = ?";
        return jdbcTemplate.update(sql, id, userId);
    }
}
