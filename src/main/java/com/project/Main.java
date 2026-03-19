package com.project;

import com.project.dao.NoteDAO;
import com.project.service.NoteService;
import com.project.ui.MainDashboard;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            NoteDAO noteDAO = new NoteDAO();
            NoteService noteService = new NoteService(noteDAO);

            new MainDashboard(noteService);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}