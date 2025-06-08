package com.todo.ui;

import com.todo.model.Todo;
import com.todo.service.TodoService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TodoFrame extends JFrame {
    private final TodoService todoService;
    private final TodoTableModel tableModel;
    private JTable todoTable;
    
    public TodoFrame() {
        this.todoService = new TodoService();
        this.tableModel = new TodoTableModel();
        initComponents();
        loadTodos();
    }
    
    private void initComponents() {
        setTitle("To-Do List Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Header
        JLabel headerLabel = new JLabel("My Tasks", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        add(headerLabel, BorderLayout.NORTH);
        
        // Table
        todoTable = new JTable(tableModel);
        todoTable.setRowHeight(35);
        todoTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        todoTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        todoTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Column widths
        todoTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        todoTable.getColumnModel().getColumn(0).setMaxWidth(50);
        todoTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        todoTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        todoTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        
        // Center align date column
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        todoTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        
        // Checkbox click handler
        todoTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int column = todoTable.columnAtPoint(e.getPoint());
                int row = todoTable.rowAtPoint(e.getPoint());
                if (column == 0 && row >= 0) {
                    Todo todo = tableModel.getTodoAt(row);
                    if (todo != null) {
                        todoService.toggleComplete(todo.getId());
                        loadTodos();
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(todoTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
        add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 15, 10));
        
        JButton addButton = createStyledButton("Add Task", new Color(46, 125, 50));
        addButton.addActionListener(e -> addTodo());
        
        JButton editButton = createStyledButton("Edit", new Color(25, 118, 210));
        editButton.addActionListener(e -> editTodo());
        
        JButton deleteButton = createStyledButton("Delete", new Color(198, 40, 40));
        deleteButton.addActionListener(e -> deleteTodo());
        
        JButton refreshButton = createStyledButton("Refresh", new Color(97, 97, 97));
        refreshButton.addActionListener(e -> loadTodos());
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        setPreferredSize(new Dimension(800, 500));
        pack();
        setLocationRelativeTo(null);
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private void loadTodos() {
        tableModel.setTodos(todoService.getAllTodos());
    }
    
    private void addTodo() {
        TodoDialog dialog = new TodoDialog(this, "Add New Task", null);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            try {
                todoService.createTodo(dialog.getTitleText(), dialog.getDescription());
                loadTodos();
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void editTodo() {
        int selectedRow = todoTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a task to edit", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Todo todo = tableModel.getTodoAt(selectedRow);
        if (todo == null) return;
        
        TodoDialog dialog = new TodoDialog(this, "Edit Task", todo);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            try {
                todoService.updateTodo(todo.getId(), dialog.getTitleText(), dialog.getDescription(), dialog.isCompleted());
                loadTodos();
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void deleteTodo() {
        int selectedRow = todoTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a task to delete", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Todo todo = tableModel.getTodoAt(selectedRow);
        if (todo == null) return;
        
        int confirm = JOptionPane.showConfirmDialog(
            this, 
            "Are you sure you want to delete: " + todo.getTitle() + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            todoService.deleteTodo(todo.getId());
            loadTodos();
        }
    }
}
