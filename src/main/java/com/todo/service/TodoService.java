package com.todo.service;

import com.todo.model.Todo;
import com.todo.repository.TodoRepository;

import java.util.List;
import java.util.Optional;

public class TodoService {
    private final TodoRepository repository;
    
    public TodoService() {
        this.repository = new TodoRepository();
    }
    
    public List<Todo> getAllTodos() {
        return repository.findAll();
    }
    
    public Optional<Todo> getTodoById(String id) {
        return repository.findById(id);
    }
    
    public Todo createTodo(String title, String description) {
        validateTitle(title);
        validateDescription(description);
        
        Todo todo = new Todo(title, description);
        return repository.save(todo);
    }
    
    public Todo updateTodo(String id, String title, String description, boolean completed) {
        validateTitle(title);
        validateDescription(description);
        
        Optional<Todo> existingTodo = repository.findById(id);
        if (existingTodo.isEmpty()) {
            throw new IllegalArgumentException("Todo not found with id: " + id);
        }
        
        Todo todo = existingTodo.get();
        todo.setTitle(title);
        todo.setDescription(description);
        todo.setCompleted(completed);
        
        return repository.update(todo);
    }
    
    public void toggleComplete(String id) {
        Optional<Todo> existingTodo = repository.findById(id);
        if (existingTodo.isEmpty()) {
            throw new IllegalArgumentException("Todo not found with id: " + id);
        }
        
        Todo todo = existingTodo.get();
        todo.setCompleted(!todo.isCompleted());
        repository.update(todo);
    }
    
    public void deleteTodo(String id) {
        repository.delete(id);
    }
    
    private void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (title.length() > 100) {
            throw new IllegalArgumentException("Title must be 100 characters or less");
        }
    }
    
    private void validateDescription(String description) {
        if (description != null && description.length() > 500) {
            throw new IllegalArgumentException("Description must be 500 characters or less");
        }
    }
}
