package com.notes.controller;

import com.notes.model.Note;
import com.notes.repository.NoteRepository;
import com.notes.view.MainView;

import java.util.List;

/**
 * Connects the MainView (UI) with the NoteRepository (persistence).
 */
public class NoteController {
    private final MainView view;
    private final NoteRepository repo;
    private Note current;

    public NoteController(MainView view, NoteRepository repo) {
        this.view = view;
        this.repo = repo;

        view.onNew    = this::createNew;
        view.onSearch = this::search;
        view.onSelect = this::select;
        view.onSave   = this::save;
        view.onDelete = this::delete;
    }

    public void start() {
        refresh(null);
    }

    private void refresh(String keepId) {
        List<Note> notes = repo.findAll();
        view.setNotes(notes, keepId);
        if (notes.isEmpty()) {
            current = null;
            view.clearEditor();
        }
    }

    private void createNew() {
        Note n = new Note("Untitled note", "", java.util.Collections.emptyList());
        repo.save(n);
        current = n;
        refresh(n.getId());
        view.showNote(n);
    }

    private void search(String q) {
        List<Note> notes = repo.search(q);
        view.setNotes(notes, current == null ? null : current.getId());
        if (notes.isEmpty()) view.clearEditor();
    }

    private void select(Note n) {
        current = n;
        view.showNote(n);
    }

    private void save() {
        if (current == null) return;
        String title = view.getTitleText().trim();
        if (title.isEmpty()) {
            view.warn("Title cannot be empty.");
            return;
        }
        current.setTitle(title);
        current.setContent(view.getBodyText());
        current.setTagsFromString(view.getTagsText());
        try {
            repo.save(current);
            refresh(current.getId());
            view.showNote(current);
            view.info("Note saved.");
        } catch (Exception e) {
            view.warn("Failed to save note: " + e.getMessage());
        }
    }

    private void delete() {
        if (current == null) return;
        if (!view.confirmDelete()) return;
        try {
            repo.delete(current.getId());
            current = null;
            refresh(null);
        } catch (Exception e) {
            view.warn("Failed to delete note: " + e.getMessage());
        }
    }
}
