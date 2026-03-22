package com.dio.board.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A column within a {@link Board}. Contains an ordered list of {@link Card} instances.
 */
public class BoardColumn {

    private Long id;
    private String name;
    private int order;
    private BoardColumnKindEnum kind;
    private Board board;
    private final List<Card> cards = new ArrayList<>();

    public BoardColumn() {}

    public BoardColumn(Long id, String name, int order, BoardColumnKindEnum kind) {
        this.id    = id;
        this.name  = name;
        this.order = order;
        this.kind  = kind;
    }

    // ── Cards ─────────────────────────────────

    public void addCard(Card card) {
        card.setColumn(this);
        cards.add(card);
    }

    public boolean removeCard(Card card) {
        return cards.remove(card);
    }

    public int cardCount() { return cards.size(); }

    // ── Getters / Setters ─────────────────────

    public Long getId()                             { return id; }
    public void setId(Long id)                      { this.id = id; }
    public String getName()                         { return name; }
    public void setName(String name)                { this.name = name; }
    public int getOrder()                           { return order; }
    public void setOrder(int order)                 { this.order = order; }
    public BoardColumnKindEnum getKind()            { return kind; }
    public void setKind(BoardColumnKindEnum kind)   { this.kind = kind; }
    public Board getBoard()                         { return board; }
    public void setBoard(Board board)               { this.board = board; }
    public List<Card> getCards()                    { return List.copyOf(cards); }

    @Override
    public String toString() {
        return "BoardColumn{id=" + id + ", name='" + name + "', kind=" + kind
                + ", cards=" + cards.size() + "}";
    }
}
