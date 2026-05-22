package com.notes;

import com.notes.controller.NoteController;
import com.notes.repository.NoteRepository;
import com.notes.view.MainView;

import javax.swing.*;

/**
 * Application entry point.
 *
 *   javac -d out $(find src -name "*.java")
 *   java  -cp out com.notes.Main
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        SwingUtilities.invokeLater(() -> {
            MainView view = new MainView();
            NoteRepository repo = new NoteRepository();
            NoteController controller = new NoteController(view, repo);
            controller.start();
            view.setVisible(true);
        });
    }
}
