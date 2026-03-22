package com.dio.board.model;

import java.time.LocalDateTime;

/**
 * A card (task) that lives inside a {@link BoardColumn}.
 */
public class Card {

    private Long id;
    private String title;
    private String description;
    private boolean blocked;
    private String blockReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BoardColumn column;

    public Card() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Card(Long id, String title, String description) {
        this();
        this.id          = id;
        this.title       = title;
        this.description = description;
    }

    // ── Block / Unblock ───────────────────────

    public void block(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Block reason cannot be blank.");
        }
        this.blocked     = true;
        this.blockReason = reason;
        touch();
    }

    public void unblock() {
        this.blocked     = false;
        this.blockReason = null;
        touch();
    }

    private void touch() { this.updatedAt = LocalDateTime.now(); }

    // ── Getters / Setters ─────────────────────

    public Long getId()                         { return id; }
    public void setId(Long id)                  { this.id = id; }
    public String getTitle()                    { return title; }
    public void setTitle(String title)          { this.title = title; touch(); }
    public String getDescription()              { return description; }
    public void setDescription(String desc)     { this.description = desc; touch(); }
    public boolean isBlocked()                  { return blocked; }
    public String getBlockReason()              { return blockReason; }
    public LocalDateTime getCreatedAt()         { return createdAt; }
    public void setCreatedAt(LocalDateTime t)   { this.createdAt = t; }
    public LocalDateTime getUpdatedAt()         { return updatedAt; }
    public void setUpdatedAt(LocalDateTime t)   { this.updatedAt = t; }
    public BoardColumn getColumn()              { return column; }
    public void setColumn(BoardColumn col)      { this.column = col; }

    @Override
    public String toString() {
        return "Card{id=" + id + ", title='" + title + "'"
                + (blocked ? ", BLOCKED" : "") + "}";
    }
}
