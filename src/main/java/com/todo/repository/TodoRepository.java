package com.todo.repository;

import com.todo.database.DatabaseConnection;
import com.todo.model.Todo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TodoRepository {
    private final DatabaseConnection dbConnection;
    
    public TodoRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    public List<Todo> findAll() {
        List<Todo> todos = new ArrayList<>();
        String sql = "SELECT * FROM todos ORDER BY created_at DESC";
        
        try (Statement stmt = dbConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                todos.add(mapResultSetToTodo(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching todos", e);
        }
        return todos;
    }
    
    public Optional<Todo> findById(String id) {
        String sql = "SELECT * FROM todos WHERE id = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToTodo(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching todo by id", e);
        }
        return Optional.empty();
    }
    
    public Todo save(Todo todo) {
        String sql = "INSERT INTO todos (id, title, description, completed, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.setString(2, todo.getTitle());
            pstmt.setString(3, todo.getDescription());
            pstmt.setBoolean(4, todo.isCompleted());
            pstmt.setTimestamp(5, Timestamp.valueOf(now));
            pstmt.setTimestamp(6, Timestamp.valueOf(now));
            pstmt.executeUpdate();
            
            todo.setId(id);
            todo.setCreated_at(now);
            todo.setUpdated_at(now);
        } catch (SQLException e) {
            throw new RuntimeException("Error saving todo", e);
        }
        return todo;
    }
    
    public Todo update(Todo todo) {
        String sql = "UPDATE todos SET title = ?, description = ?, completed = ?, updated_at = ? WHERE id = ?";
        LocalDateTime now = LocalDateTime.now();
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, todo.getTitle());
            pstmt.setString(2, todo.getDescription());
            pstmt.setBoolean(3, todo.isCompleted());
            pstmt.setTimestamp(4, Timestamp.valueOf(now));
            pstmt.setString(5, todo.getId());
            pstmt.executeUpdate();
            
            todo.setUpdated_at(now);
        } catch (SQLException e) {
            throw new RuntimeException("Error updating todo", e);
        }
        return todo;
    }
    
    public void delete(String id) {
        String sql = "DELETE FROM todos WHERE id = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting todo", e);
        }
    }
    
    private Todo mapResultSetToTodo(ResultSet rs) throws SQLException {
        return new Todo(
            rs.getString("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getBoolean("completed"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}
