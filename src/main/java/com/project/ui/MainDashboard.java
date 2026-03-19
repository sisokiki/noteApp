package com.project.ui;

import com.project.model.Note;
import com.project.service.NoteService;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainDashboard extends JFrame {
    private final NoteService noteService;
    private DefaultListModel<Note> listModel = new DefaultListModel<>();
    private JList<Note> noteList = new JList<>(listModel);
    private JTextField titleField = new JTextField(20);
    private JTextArea contentArea = new JTextArea(10, 30);

    private Font listFont = new Font("Segoe UI", Font.PLAIN, 18);
    private Font titleFont = new Font("Segoe UI", Font.BOLD, 26);
    private Font editorFont = new Font("Consolas", Font.PLAIN, 20);

    public MainDashboard(NoteService noteService) {
        this.noteService = noteService;
        setTitle("Modern Notes");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setBorder(new EmptyBorder(15, 15, 15, 15));
        root.setBackground(new Color(245, 245, 245));
        setContentPane(root);

        //SIDEBAR (Left)
        JPanel sidebar = new JPanel(new BorderLayout(10, 10));
        sidebar.setPreferredSize(new Dimension(300, 0));
        sidebar.setOpaque(false);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(220, 220, 220)),
                new EmptyBorder(0, 5, 0, 15)
        ));

        JLabel sidebarLabel = new JLabel("MY NOTES");
        sidebarLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sidebarLabel.setForeground(Color.GRAY);

        // UPDATED
        noteList.setCellRenderer(new NoteListRenderer());
        noteList.setFont(listFont);
        noteList.setSelectionBackground(new Color(0, 120, 215));
        noteList.setSelectionForeground(Color.WHITE);
        noteList.setFixedCellHeight(50); // Increased height for better padding with the border

        JScrollPane listScroll = new JScrollPane(noteList);
        listScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton newBtn = createStyledButton("+ New Note", new Color(0, 120, 215));
        JButton refreshBtn = createStyledButton("Refresh List", new Color(108, 117, 125));

        JPanel sidebarBottom = new JPanel(new GridLayout(2, 1, 0, 5));
        sidebarBottom.setOpaque(false);
        sidebarBottom.add(newBtn);
        sidebarBottom.add(refreshBtn);

        sidebar.add(sidebarLabel, BorderLayout.NORTH);
        sidebar.add(listScroll, BorderLayout.CENTER);
        sidebar.add(sidebarBottom, BorderLayout.SOUTH);

        //EDITOR (Center)
        JPanel editorPanel = new JPanel(new BorderLayout(15, 15));
        editorPanel.setBackground(Color.WHITE);
        editorPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210), 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        titleField.setFont(titleFont);
        titleField.setBackground(Color.WHITE);
        titleField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0, 120, 215)),
                BorderFactory.createEmptyBorder(5, 5, 10, 5)
        ));

        contentArea.setFont(editorFont);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane editorScroll = new JScrollPane(contentArea);
        editorScroll.setBorder(null);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        JButton saveBtn = createStyledButton("Save", new Color(40, 167, 69));
        JButton deleteBtn = createStyledButton("Delete", new Color(220, 53, 69));

        actionPanel.add(deleteBtn);
        actionPanel.add(saveBtn);

        editorPanel.add(titleField, BorderLayout.NORTH);
        editorPanel.add(editorScroll, BorderLayout.CENTER);
        editorPanel.add(actionPanel, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);
        root.add(editorPanel, BorderLayout.CENTER);

        //ACTIONS
        newBtn.addActionListener(e -> clearFields());
        saveBtn.addActionListener(e -> handleSave());
        deleteBtn.addActionListener(e -> handleDelete());
        refreshBtn.addActionListener(e -> refreshData());
        noteList.addListSelectionListener(e -> handleSelection());

        refreshData();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    //NEW
    private class NoteListRenderer extends DefaultListCellRenderer {
        private final Border padding = new EmptyBorder(10, 15, 10, 15);
        private final Border bottomLine = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230));
        private final Border combinedBorder = BorderFactory.createCompoundBorder(bottomLine, padding);

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setBorder(combinedBorder);
            label.setFont(listFont);
            return label;
        }
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(100, 35));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void refreshData() {
        listModel.clear();
        noteService.fetchAllNotes().forEach(listModel::addElement);
    }

    private void handleSelection() {
        if (!noteList.getValueIsAdjusting()) {
            Note s = noteList.getSelectedValue();
            if (s != null) {
                titleField.setText(s.getTitle());
                contentArea.setText(s.getContent());
            }
        }
    }

    private void handleSave() {
        String title = titleField.getText();
        String content = contentArea.getText();
        Note selected = noteList.getSelectedValue();

        boolean success;
        if (selected != null) {
            success = noteService.modifyNote(selected.getId(), title, content);
            if (success) JOptionPane.showMessageDialog(this, "Note Updated!");
        } else {
            success = noteService.createNote(title, content);
            if (success) {
                JOptionPane.showMessageDialog(this, "Note Created!");
                clearFields();
            }
        }

        if (success) {
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Title cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        Note s = noteList.getSelectedValue();
        if (s != null && JOptionPane.showConfirmDialog(this, "Delete this note?") == 0) {
            if (noteService.removeNote(s.getId())) {
                clearFields();
                refreshData();
            }
        }
    }

    private void clearFields() {
        noteList.clearSelection();
        titleField.setText("");
        contentArea.setText("");
        titleField.requestFocus();
    }
}