package com.project.service;

import com.project.dao.NoteDAO;
import com.project.model.Note;
import java.util.List;

public class NoteService {
    private final NoteDAO noteDAO;

    public NoteService(NoteDAO noteDAO) {
        this.noteDAO = noteDAO;
    }

    public List<Note> fetchAllNotes() {
        return noteDAO.getAllNotes();
    }

    public boolean createNote(String title, String content) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }
        return noteDAO.saveNote(title.trim(), content);
    }

    public boolean modifyNote(int id, String title, String content) {
        if (id <= 0 || title == null || title.trim().isEmpty()) {
            return false;
        }
        return noteDAO.updateNote(id, title.trim(), content);
    }

    public boolean removeNote(int id) {
        return noteDAO.deleteNote(id);
    }
}