package com.todo.ui;

import com.todo.model.Todo;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TodoTableModel extends AbstractTableModel {
    private static final String[] COLUMN_NAMES = {"Done", "Title", "Description", "Created"};
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    
    private List<Todo> todos;
    
    public TodoTableModel() {
        this.todos = new ArrayList<>();
    }
    
    public void setTodos(List<Todo> todos) {
        this.todos = todos;
        fireTableDataChanged();
    }
    
    public Todo getTodoAt(int row) {
        if (row >= 0 && row < todos.size()) {
            return todos.get(row);
        }
        return null;
    }
    
    @Override
    public int getRowCount() {
        return todos.size();
    }
    
    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }
    
    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }
    
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 0) {
            return Boolean.class;
        }
        return String.class;
    }
    
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Todo todo = todos.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> todo.isCompleted();
            case 1 -> todo.getTitle();
            case 2 -> todo.getDescription() != null ? todo.getDescription() : "";
            case 3 -> todo.getCreated_at().format(DATE_FORMATTER);
            default -> null;
        };
    }
    
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex == 0; // Only checkbox is editable
    }
}
