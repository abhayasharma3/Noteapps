package com.notes.repository;

import com.notes.model.Note;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Lightweight JSON-style repository persisting notes to a single file in
 * the user's home directory. Implemented with a small hand-written parser
 * so there is zero external dependency.
 */
public class NoteRepository {
    private final Path file;
    private final List<Note> notes = new ArrayList<>();

    public NoteRepository() {
        this(Paths.get(System.getProperty("user.home"), ".note_app", "notes.json"));
    }

    public NoteRepository(Path file) {
        this.file = file;
        try {
            Files.createDirectories(file.getParent());
            if (!Files.exists(file)) {
                Files.write(file, "[]".getBytes(StandardCharsets.UTF_8));
            }
            load();
        } catch (IOException e) {
            System.err.println("Failed to initialize repository: " + e.getMessage());
        }
    }

    public synchronized List<Note> findAll() {
        List<Note> copy = new ArrayList<>(notes);
        copy.sort((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()));
        return copy;
    }

    public synchronized List<Note> search(String query) {
        if (query == null || query.trim().isEmpty()) return findAll();
        String q = query.toLowerCase().trim();
        List<Note> out = new ArrayList<>();
        for (Note n : findAll()) {
            if (n.getTitle().toLowerCase().contains(q)
                    || n.getContent().toLowerCase().contains(q)
                    || n.getTagsAsString().toLowerCase().contains(q)) {
                out.add(n);
            }
        }
        return out;
    }

    public synchronized void save(Note n) {
        n.touch();
        boolean replaced = false;
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId().equals(n.getId())) {
                notes.set(i, n);
                replaced = true;
                break;
            }
        }
        if (!replaced) notes.add(n);
        persist();
    }

    public synchronized void delete(String id) {
        notes.removeIf(n -> n.getId().equals(id));
        persist();
    }

    // ---------- persistence ----------

    private void persist() {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < notes.size(); i++) {
            Note n = notes.get(i);
            sb.append("  {");
            sb.append("\"id\":\"").append(esc(n.getId())).append("\",");
            sb.append("\"title\":\"").append(esc(n.getTitle())).append("\",");
            sb.append("\"content\":\"").append(esc(n.getContent())).append("\",");
            sb.append("\"tags\":[");
            for (int j = 0; j < n.getTags().size(); j++) {
                sb.append("\"").append(esc(n.getTags().get(j))).append("\"");
                if (j < n.getTags().size() - 1) sb.append(",");
            }
            sb.append("],");
            sb.append("\"createdAt\":\"").append(n.getCreatedAt().toString()).append("\",");
            sb.append("\"updatedAt\":\"").append(n.getUpdatedAt().toString()).append("\"");
            sb.append("}");
            if (i < notes.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]\n");
        try {
            Files.write(file, sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("Failed to persist notes: " + e.getMessage());
        }
    }

    private void load() {
        notes.clear();
        try {
            String raw = new String(Files.readAllBytes(file), StandardCharsets.UTF_8).trim();
            if (raw.isEmpty() || raw.equals("[]")) return;
            List<Map<String, Object>> arr = new JsonParser(raw).parseArray();
            for (Map<String, Object> obj : arr) {
                Note n = new Note();
                n.setId((String) obj.getOrDefault("id", n.getId()));
                n.setTitle((String) obj.getOrDefault("title", ""));
                n.setContent((String) obj.getOrDefault("content", ""));
                Object t = obj.get("tags");
                List<String> tags = new ArrayList<>();
                if (t instanceof List) {
                    for (Object o : (List<?>) t) tags.add(String.valueOf(o));
                }
                n.setTags(tags);
                try { n.setCreatedAt(LocalDateTime.parse((String) obj.get("createdAt"))); } catch (Exception ignored) {}
                try { n.setUpdatedAt(LocalDateTime.parse((String) obj.get("updatedAt"))); } catch (Exception ignored) {}
                notes.add(n);
            }
        } catch (Exception e) {
            System.err.println("Failed to load notes: " + e.getMessage());
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\': out.append("\\\\"); break;
                case '"':  out.append("\\\""); break;
                case '\n': out.append("\\n");  break;
                case '\r': out.append("\\r");  break;
                case '\t': out.append("\\t");  break;
                default:
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
            }
        }
        return out.toString();
    }

    /** Minimal JSON parser for the subset produced by this repository. */
    private static class JsonParser {
        private final String s;
        private int i = 0;
        JsonParser(String s) { this.s = s; }

        List<Map<String, Object>> parseArray() {
            List<Map<String, Object>> out = new ArrayList<>();
            skip();
            expect('[');
            skip();
            if (peek() == ']') { i++; return out; }
            while (true) {
                skip();
                out.add(parseObject());
                skip();
                if (peek() == ',') { i++; continue; }
                if (peek() == ']') { i++; break; }
                throw new RuntimeException("Expected , or ] at " + i);
            }
            return out;
        }

        Map<String, Object> parseObject() {
            Map<String, Object> out = new LinkedHashMap<>();
            skip();
            expect('{');
            skip();
            if (peek() == '}') { i++; return out; }
            while (true) {
                skip();
                String key = parseString();
                skip();
                expect(':');
                skip();
                out.put(key, parseValue());
                skip();
                if (peek() == ',') { i++; continue; }
                if (peek() == '}') { i++; break; }
                throw new RuntimeException("Expected , or } at " + i);
            }
            return out;
        }

        Object parseValue() {
            skip();
            char c = peek();
            if (c == '"') return parseString();
            if (c == '[') return parseStringArray();
            if (c == '{') return parseObject();
            // literal (number/bool/null)
            StringBuilder sb = new StringBuilder();
            while (i < s.length() && ",}]".indexOf(s.charAt(i)) < 0 && !Character.isWhitespace(s.charAt(i))) {
                sb.append(s.charAt(i++));
            }
            return sb.toString();
        }

        List<Object> parseStringArray() {
            List<Object> out = new ArrayList<>();
            expect('[');
            skip();
            if (peek() == ']') { i++; return out; }
            while (true) {
                skip();
                out.add(parseValue());
                skip();
                if (peek() == ',') { i++; continue; }
                if (peek() == ']') { i++; break; }
                throw new RuntimeException("Expected , or ] at " + i);
            }
            return out;
        }

        String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\' && i < s.length()) {
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'u':
                            String hex = s.substring(i, i + 4);
                            sb.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                            break;
                        default: sb.append(e);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new RuntimeException("Unterminated string");
        }

        char peek() { return s.charAt(i); }
        void expect(char c) {
            if (i >= s.length() || s.charAt(i) != c)
                throw new RuntimeException("Expected " + c + " at " + i);
            i++;
        }
        void skip() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }
    }
}
