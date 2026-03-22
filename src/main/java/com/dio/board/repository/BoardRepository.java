package com.dio.board.repository;

import com.dio.board.model.Board;
import com.dio.board.model.BoardColumn;
import com.dio.board.model.BoardColumnKindEnum;
import com.dio.board.model.Card;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC-based repository for {@link Board} persistence (H2 embedded DB).
 * No ORM — plain SQL with PreparedStatement for full transparency.
 */
public class BoardRepository {

    // ── Board CRUD ────────────────────────────

    public Board save(Board board) throws SQLException {
        if (board.getId() == null) {
            String sql = "INSERT INTO board (name) VALUES (?)";
            try (Connection c = DatabaseConfig.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, board.getName());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) board.setId(rs.getLong(1));
                }
            }
        } else {
            String sql = "UPDATE board SET name = ? WHERE id = ?";
            try (Connection c = DatabaseConfig.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, board.getName());
                ps.setLong(2, board.getId());
                ps.executeUpdate();
            }
        }
        return board;
    }

    public Optional<Board> findById(Long id) throws SQLException {
        String sql = """
                SELECT b.id AS bid, b.name AS bname,
                       bc.id AS cid, bc.name AS cname, bc.col_order, bc.kind,
                       ca.id AS aid, ca.title, ca.description, ca.blocked, ca.block_reason,
                       ca.created_at, ca.updated_at
                FROM board b
                LEFT JOIN board_column bc ON bc.board_id = b.id
                LEFT JOIN card ca ON ca.column_id = bc.id
                WHERE b.id = ?
                ORDER BY bc.col_order, ca.id
                """;
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return buildBoardFromResultSet(rs).stream().findFirst();
            }
        }
    }

    public List<Board> findAll() throws SQLException {
        String sql = """
                SELECT b.id AS bid, b.name AS bname,
                       bc.id AS cid, bc.name AS cname, bc.col_order, bc.kind,
                       ca.id AS aid, ca.title, ca.description, ca.blocked, ca.block_reason,
                       ca.created_at, ca.updated_at
                FROM board b
                LEFT JOIN board_column bc ON bc.board_id = b.id
                LEFT JOIN card ca ON ca.column_id = bc.id
                ORDER BY b.id, bc.col_order, ca.id
                """;
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return buildBoardFromResultSet(rs);
        }
    }

    public void deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM board WHERE id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    // ── Column CRUD ───────────────────────────

    public BoardColumn saveColumn(BoardColumn column) throws SQLException {
        if (column.getId() == null) {
            String sql = "INSERT INTO board_column (name, col_order, kind, board_id) VALUES (?,?,?,?)";
            try (Connection c = DatabaseConfig.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, column.getName());
                ps.setInt(2, column.getOrder());
                ps.setString(3, column.getKind().name());
                ps.setLong(4, column.getBoard().getId());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) column.setId(rs.getLong(1));
                }
            }
        }
        return column;
    }

    // ── Card CRUD ─────────────────────────────

    public Card saveCard(Card card) throws SQLException {
        if (card.getId() == null) {
            String sql = "INSERT INTO card (title, description, blocked, block_reason, created_at, updated_at, column_id) VALUES (?,?,?,?,?,?,?)";
            try (Connection c = DatabaseConfig.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, card.getTitle());
                ps.setString(2, card.getDescription());
                ps.setBoolean(3, card.isBlocked());
                ps.setString(4, card.getBlockReason());
                ps.setTimestamp(5, Timestamp.valueOf(card.getCreatedAt()));
                ps.setTimestamp(6, Timestamp.valueOf(card.getUpdatedAt()));
                ps.setLong(7, card.getColumn().getId());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) card.setId(rs.getLong(1));
                }
            }
        } else {
            String sql = "UPDATE card SET title=?, description=?, blocked=?, block_reason=?, updated_at=?, column_id=? WHERE id=?";
            try (Connection c = DatabaseConfig.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, card.getTitle());
                ps.setString(2, card.getDescription());
                ps.setBoolean(3, card.isBlocked());
                ps.setString(4, card.getBlockReason());
                ps.setTimestamp(5, Timestamp.valueOf(card.getUpdatedAt()));
                ps.setLong(6, card.getColumn().getId());
                ps.setLong(7, card.getId());
                ps.executeUpdate();
            }
        }
        return card;
    }

    public void deleteCard(Long cardId) throws SQLException {
        String sql = "DELETE FROM card WHERE id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, cardId);
            ps.executeUpdate();
        }
    }

    // ── Mapping helper ────────────────────────

    private List<Board> buildBoardFromResultSet(ResultSet rs) throws SQLException {
        Map<Long, Board> boardMap = new LinkedHashMap<>();
        Map<Long, BoardColumn> colMap = new LinkedHashMap<>();

        while (rs.next()) {
            long bid = rs.getLong("bid");
            Board board = boardMap.computeIfAbsent(bid, k -> {
                try {
                    return new Board(k, rs.getString("bname"));
                } catch (SQLException e) { throw new RuntimeException(e); }
            });

            long cid = rs.getLong("cid");
            if (cid != 0) {
                BoardColumn col = colMap.computeIfAbsent(cid, k -> {
                    try {
                        var c2 = new BoardColumn(k,
                                rs.getString("cname"),
                                rs.getInt("col_order"),
                                BoardColumnKindEnum.valueOf(rs.getString("kind")));
                        board.addColumn(c2);
                        return c2;
                    } catch (SQLException e) { throw new RuntimeException(e); }
                });

                long aid = rs.getLong("aid");
                if (aid != 0) {
                    Card card = new Card(aid, rs.getString("title"), rs.getString("description"));
                    card.setBlocked(rs.getBoolean("blocked"));
                    card.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    card.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                    String br = rs.getString("block_reason");
                    if (br != null) card.block(br);
                    col.addCard(card);
                }
            }
        }
        return new ArrayList<>(boardMap.values());
    }
}
