package com.notes.view;

import com.notes.model.Note;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Main application window — modern, minimalist, two-column layout.
 *
 * Forest-green accents (#2E7D32), off-white canvas (#F7F8F7),
 * dark charcoal text (#212121), Segoe UI typography.
 */
public class MainView extends JFrame {
    // ---------- palette ----------
    public static final Color ACCENT      = new Color(0x2E7D32);
    public static final Color ACCENT_DARK = new Color(0x1B5E20);
    public static final Color ACCENT_SOFT = new Color(0xE8F5E9);
    public static final Color BG          = new Color(0xF7F8F7);
    public static final Color CARD        = Color.WHITE;
    public static final Color BORDER      = new Color(0xE3E5E3);
    public static final Color TEXT        = new Color(0x212121);
    public static final Color MUTED       = new Color(0x757575);
    public static final Color DANGER      = new Color(0xD32F2F);

    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_H       = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);

    // ---------- widgets ----------
    private final JTextField searchField = new JTextField();
    private final DefaultListModel<Note> listModel = new DefaultListModel<>();
    private final JList<Note> noteList = new JList<>(listModel);

    private final JTextField titleField = new JTextField();
    private final JTextField tagsField  = new JTextField();
    private final JTextArea  bodyArea   = new JTextArea();
    private final JLabel     metaLabel  = new JLabel(" ");

    private final RoundedButton newButton    = new RoundedButton("+ New Note", ACCENT, Color.WHITE);
    private final RoundedButton saveButton   = new RoundedButton("Save", ACCENT, Color.WHITE);
    private final RoundedButton deleteButton = new RoundedButton("Delete", DANGER, Color.WHITE);

    // ---------- callbacks (wired by controller) ----------
    public Runnable onNew;
    public Consumer<String> onSearch;
    public Consumer<Note> onSelect;
    public Runnable onSave;
    public Runnable onDelete;

    public MainView() {
        super("Notes — Modern Java Desktop App");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildWorkspace(), BorderLayout.CENTER);

        wireEvents();
        setEditorEnabled(false);
    }

    // ====================================================================
    // Sidebar
    // ====================================================================
    private JComponent buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(320, 0));
        side.setBackground(CARD);
        side.setBorder(new MatteBorder(0, 0, 0, 1, BORDER));

        // header
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setBackground(CARD);
        header.setBorder(new EmptyBorder(18, 18, 12, 18));
        JLabel logo = new JLabel("📝  Notes");
        logo.setFont(FONT_TITLE);
        logo.setForeground(ACCENT_DARK);
        header.add(logo, BorderLayout.NORTH);

        styleTextField(searchField, "Search notes, tags, content...");
        header.add(searchField, BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(10, 0, 0, 0));
        actions.add(newButton, BorderLayout.CENTER);
        header.add(actions, BorderLayout.SOUTH);

        side.add(header, BorderLayout.NORTH);

        // list
        noteList.setCellRenderer(new NoteCellRenderer());
        noteList.setBackground(CARD);
        noteList.setFixedCellHeight(74);
        noteList.setBorder(new EmptyBorder(4, 8, 8, 8));
        noteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(noteList,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CARD);
        side.add(scroll, BorderLayout.CENTER);

        return side;
    }

    // ====================================================================
    // Workspace
    // ====================================================================
    private JComponent buildWorkspace() {
        JPanel work = new JPanel(new BorderLayout());
        work.setBackground(BG);
        work.setBorder(new EmptyBorder(22, 26, 22, 26));

        // top bar — title + actions
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        titleField.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleField.setForeground(TEXT);
        titleField.setBackground(BG);
        titleField.setBorder(new EmptyBorder(4, 2, 8, 2));
        titleField.putClientProperty("placeholder", "Note title");
        top.add(titleField, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        btns.add(saveButton);
        btns.add(deleteButton);
        top.add(btns, BorderLayout.EAST);

        work.add(top, BorderLayout.NORTH);

        // center card — tags, meta, body
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(18, 22, 18, 22)));

        JPanel meta = new JPanel(new GridBagLayout());
        meta.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.weightx = 0; g.insets = new Insets(0, 0, 6, 10);
        g.anchor = GridBagConstraints.WEST;
        JLabel tagL = new JLabel("Tags");
        tagL.setFont(FONT_H); tagL.setForeground(MUTED);
        meta.add(tagL, g);

        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        styleTextField(tagsField, "comma, separated, tags");
        meta.add(tagsField, g);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 12, 0);
        metaLabel.setFont(FONT_SMALL);
        metaLabel.setForeground(MUTED);
        meta.add(metaLabel, g);

        card.add(meta, BorderLayout.NORTH);

        bodyArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        bodyArea.setForeground(TEXT);
        bodyArea.setBackground(CARD);
        bodyArea.setLineWrap(true);
        bodyArea.setWrapStyleWord(true);
        bodyArea.setBorder(new EmptyBorder(8, 0, 0, 0));

        JScrollPane bodyScroll = new JScrollPane(bodyArea);
        bodyScroll.setBorder(new MatteBorder(1, 0, 0, 0, BORDER));
        bodyScroll.getViewport().setBackground(CARD);
        card.add(bodyScroll, BorderLayout.CENTER);

        work.add(card, BorderLayout.CENTER);
        return work;
    }

    // ====================================================================
    // Events
    // ====================================================================
    private void wireEvents() {
        newButton.addActionListener(e -> { if (onNew != null) onNew.run(); });
        saveButton.addActionListener(e -> { if (onSave != null) onSave.run(); });
        deleteButton.addActionListener(e -> { if (onDelete != null) onDelete.run(); });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            void changed() { if (onSearch != null) onSearch.accept(searchField.getText()); }
            public void insertUpdate(DocumentEvent e)  { changed(); }
            public void removeUpdate(DocumentEvent e)  { changed(); }
            public void changedUpdate(DocumentEvent e) { changed(); }
        });

        noteList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            Note n = noteList.getSelectedValue();
            if (n != null && onSelect != null) onSelect.accept(n);
        });
    }

    // ====================================================================
    // Public API used by controller
    // ====================================================================
    public void setNotes(List<Note> notes, String keepSelectedId) {
        listModel.clear();
        int selectIdx = -1;
        for (int i = 0; i < notes.size(); i++) {
            listModel.addElement(notes.get(i));
            if (keepSelectedId != null && notes.get(i).getId().equals(keepSelectedId)) selectIdx = i;
        }
        if (selectIdx >= 0) noteList.setSelectedIndex(selectIdx);
    }

    public void showNote(Note n) {
        setEditorEnabled(true);
        titleField.setText(n.getTitle());
        tagsField.setText(n.getTagsAsString());
        bodyArea.setText(n.getContent());
        bodyArea.setCaretPosition(0);
        metaLabel.setText("Last modified: " + n.getFormattedUpdatedAt());
    }

    public void clearEditor() {
        titleField.setText("");
        tagsField.setText("");
        bodyArea.setText("");
        metaLabel.setText(" ");
        setEditorEnabled(false);
    }

    public void setEditorEnabled(boolean enabled) {
        titleField.setEnabled(enabled);
        tagsField.setEnabled(enabled);
        bodyArea.setEnabled(enabled);
        saveButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
    }

    public String getTitleText()   { return titleField.getText(); }
    public String getTagsText()    { return tagsField.getText(); }
    public String getBodyText()    { return bodyArea.getText(); }

    public boolean confirmDelete() {
        int r = JOptionPane.showConfirmDialog(this,
                "Delete this note? This cannot be undone.",
                "Confirm delete",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE);
        return r == JOptionPane.OK_OPTION;
    }

    public void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notes", JOptionPane.INFORMATION_MESSAGE);
    }

    public void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notes", JOptionPane.WARNING_MESSAGE);
    }

    // ====================================================================
    // Styling helpers
    // ====================================================================
    private void styleTextField(JTextField tf, String placeholder) {
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT);
        tf.setBackground(Color.WHITE);
        tf.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        tf.putClientProperty("placeholder", placeholder);
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                tf.setBorder(new CompoundBorder(
                        new LineBorder(ACCENT, 2, true),
                        new EmptyBorder(7, 11, 7, 11)));
            }
            public void focusLost(FocusEvent e) {
                tf.setBorder(new CompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(8, 12, 8, 12)));
            }
        });
        new PlaceholderPainter(tf, placeholder);
    }

    // --------------------------------------------------------------------
    // Inner: rounded gradient button
    // --------------------------------------------------------------------
    public static class RoundedButton extends JButton {
        private final Color bg;
        private final Color fg;
        private boolean hover;

        public RoundedButton(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            this.fg = fg;
            setForeground(fg);
            setFont(FONT_H);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                public void mouseExited (MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = isEnabled() ? (hover ? bg.darker() : bg) : new Color(0xBDBDBD);
            g2.setColor(base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override public boolean isContentAreaFilled() { return false; }
    }

    // --------------------------------------------------------------------
    // Inner: list cell renderer
    // --------------------------------------------------------------------
    private static class NoteCellRenderer extends JPanel implements ListCellRenderer<Note> {
        private final JLabel title = new JLabel();
        private final JLabel preview = new JLabel();
        private final JLabel meta = new JLabel();

        NoteCellRenderer() {
            setLayout(new BorderLayout(0, 2));
            setBorder(new EmptyBorder(10, 12, 10, 12));
            title.setFont(FONT_H);
            preview.setFont(FONT_SMALL);
            preview.setForeground(MUTED);
            meta.setFont(FONT_SMALL);
            meta.setForeground(ACCENT_DARK);

            JPanel north = new JPanel(new BorderLayout());
            north.setOpaque(false);
            north.add(title, BorderLayout.CENTER);
            north.add(meta, BorderLayout.EAST);
            add(north, BorderLayout.NORTH);
            add(preview, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Note> list, Note n,
                                                      int index, boolean selected, boolean focus) {
            title.setText(n.getTitle().isEmpty() ? "Untitled" : n.getTitle());
            preview.setText(n.getPreview());
            meta.setText(n.getTags().isEmpty() ? "" : "#" + n.getTags().get(0));

            if (selected) {
                setBackground(ACCENT_SOFT);
                title.setForeground(ACCENT_DARK);
                setBorder(new CompoundBorder(
                        new MatteBorder(0, 3, 0, 0, ACCENT),
                        new EmptyBorder(10, 9, 10, 12)));
            } else {
                setBackground(CARD);
                title.setForeground(TEXT);
                setBorder(new EmptyBorder(10, 12, 10, 12));
            }
            return this;
        }
    }

    // --------------------------------------------------------------------
    // Inner: placeholder painter for text fields
    // --------------------------------------------------------------------
    private static class PlaceholderPainter {
        PlaceholderPainter(JTextField tf, String text) {
            tf.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) { tf.repaint(); }
                public void focusLost(FocusEvent e)   { tf.repaint(); }
            });
            tf.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e)  { tf.repaint(); }
                public void removeUpdate(DocumentEvent e)  { tf.repaint(); }
                public void changedUpdate(DocumentEvent e) { tf.repaint(); }
            });
            tf.addPropertyChangeListener("ui", evt -> tf.repaint());
        }
    }
}
