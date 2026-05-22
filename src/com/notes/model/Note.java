package com.notes.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Note model. Holds id, title, body, tags and timestamps.
 */
public class Note {
    private String id;
    private String title;
    private String content;
    private List<String> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Note() {
        this.id = UUID.randomUUID().toString();
        this.title = "";
        this.content = "";
        this.tags = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Note(String title, String content, List<String> tags) {
        this();
        this.title = title == null ? "" : title;
        this.content = content == null ? "" : content;
        if (tags != null) this.tags = new ArrayList<>(tags);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title == null ? "" : title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content == null ? "" : content; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags == null ? new ArrayList<>() : tags; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public void touch() { this.updatedAt = LocalDateTime.now(); }

    public String getPreview() {
        String c = content.replaceAll("\\s+", " ").trim();
        if (c.length() > 80) return c.substring(0, 80) + "...";
        return c.isEmpty() ? "No additional text" : c;
    }

    public String getTagsAsString() {
        return String.join(", ", tags);
    }

    public void setTagsFromString(String s) {
        tags.clear();
        if (s == null || s.trim().isEmpty()) return;
        for (String t : s.split(",")) {
            String tt = t.trim();
            if (!tt.isEmpty()) tags.add(tt);
        }
    }

    public String getFormattedUpdatedAt() {
        return updatedAt.format(DateTimeFormatter.ofPattern("MMM d, yyyy • HH:mm"));
    }

    @Override
    public String toString() {
        return title.isEmpty() ? "Untitled" : title;
    }
}
