package com.dio.board.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Aggregate root representing a Kanban board.
 * A board owns an ordered list of {@link BoardColumn} instances.
 */
public class Board {

    private Long id;
    private String name;
    private final List<BoardColumn> columns = new ArrayList<>();

    public Board() {}

    public Board(Long id, String name) {
        this.id   = id;
        this.name = name;
    }

    // ── Columns ──────────────────────────────

    public void addColumn(BoardColumn column) {
        column.setBoard(this);
        columns.add(column);
        columns.sort(Comparator.comparingInt(BoardColumn::getOrder));
    }

    public Optional<BoardColumn> getInitialColumn() {
        return columns.stream()
                .filter(c -> c.getKind().isInitial())
                .findFirst();
    }

    public Optional<BoardColumn> getFinalColumn() {
        return columns.stream()
                .filter(c -> c.getKind().isFinal())
                .findFirst();
    }

    public Optional<BoardColumn> getCancelColumn() {
        return columns.stream()
                .filter(c -> c.getKind().isCancel())
                .findFirst();
    }

    /**
     * Returns the next column after {@code currentColumn} in workflow order,
     * skipping the CANCEL column. Returns empty if already at FINAL.
     */
    public Optional<BoardColumn> getNextColumn(BoardColumn currentColumn) {
        int idx = columns.indexOf(currentColumn);
        for (int i = idx + 1; i < columns.size(); i++) {
            BoardColumn candidate = columns.get(i);
            if (!candidate.getKind().isCancel()) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    public boolean isValid() {
        long initial = columns.stream().filter(c -> c.getKind().isInitial()).count();
        long finalC  = columns.stream().filter(c -> c.getKind().isFinal()).count();
        long cancel  = columns.stream().filter(c -> c.getKind().isCancel()).count();
        return initial == 1 && finalC == 1 && cancel == 1;
    }

    // ── Getters / Setters ─────────────────────

    public Long getId()                         { return id; }
    public void setId(Long id)                  { this.id = id; }
    public String getName()                     { return name; }
    public void setName(String name)            { this.name = name; }
    public List<BoardColumn> getColumns()       { return List.copyOf(columns); }

    @Override
    public String toString() {
        return "Board{id=" + id + ", name='" + name + "', columns=" + columns.size() + "}";
    }
}
