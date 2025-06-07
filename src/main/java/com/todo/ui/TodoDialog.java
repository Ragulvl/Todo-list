package com.todo.ui;

import com.todo.model.Todo;

import javax.swing.*;
import java.awt.*;

public class TodoDialog extends JDialog {
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JCheckBox completedCheckbox;
    private boolean confirmed = false;
    
    public TodoDialog(Frame parent, String title, Todo todo) {
        super(parent, title, true);
        initComponents(todo);
        pack();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents(Todo todo) {
        setLayout(new BorderLayout(10, 10));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("Title:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        titleField = new JTextField(30);
        formPanel.add(titleField, gbc);
        
        // Description
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Description:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        descriptionArea = new JTextArea(5, 30);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        formPanel.add(scrollPane, gbc);
        
        // Completed checkbox (only for edit mode)
        if (todo != null) {
            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.gridwidth = 2;
            gbc.weighty = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            completedCheckbox = new JCheckBox("Completed");
            formPanel.add(completedCheckbox, gbc);
        }
        
        add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            if (validateInput()) {
                confirmed = true;
                dispose();
            }
        });
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Populate fields if editing
        if (todo != null) {
            titleField.setText(todo.getTitle());
            descriptionArea.setText(todo.getDescription());
            completedCheckbox.setSelected(todo.isCompleted());
        }
        
        setMinimumSize(new Dimension(400, 300));
    }
    
    private boolean validateInput() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required", "Validation Error", JOptionPane.ERROR_MESSAGE);
            titleField.requestFocus();
            return false;
        }
        if (title.length() > 100) {
            JOptionPane.showMessageDialog(this, "Title must be 100 characters or less", "Validation Error", JOptionPane.ERROR_MESSAGE);
            titleField.requestFocus();
            return false;
        }
        String description = descriptionArea.getText();
        if (description.length() > 500) {
            JOptionPane.showMessageDialog(this, "Description must be 500 characters or less", "Validation Error", JOptionPane.ERROR_MESSAGE);
            descriptionArea.requestFocus();
            return false;
        }
        return true;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public String getTitleText() {
        return titleField.getText().trim();
    }
    
    public String getDescription() {
        return descriptionArea.getText().trim();
    }
    
    public boolean isCompleted() {
        return completedCheckbox != null && completedCheckbox.isSelected();
    }
}
