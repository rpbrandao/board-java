package com.dio.board.ui;

import com.dio.board.exception.CardBlockedException;
import com.dio.board.exception.EntityNotFoundException;
import com.dio.board.exception.InvalidBoardOperationException;
import com.dio.board.model.*;
import com.dio.board.service.BoardService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Terminal-based menu interface for the Kanban board application.
 * All user interaction flows through this class.
 */
public class BoardMenu {

    private static final String RESET  = "\033[0m";
    private static final String BOLD   = "\033[1m";
    private static final String CYAN   = "\033[96m";
    private static final String GREEN  = "\033[92m";
    private static final String YELLOW = "\033[93m";
    private static final String RED    = "\033[91m";
    private static final String BLUE   = "\033[94m";
    private static final String GRAY   = "\033[90m";

    private final BoardService service;
    private final Scanner scanner;

    public BoardMenu(BoardService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            running = showMainMenu();
        }
        System.out.println(GREEN + "Goodbye! 👋" + RESET);
    }

    // ── Menus ─────────────────────────────────

    private boolean showMainMenu() {
        System.out.println();
        System.out.println(BOLD + CYAN + "═══ MAIN MENU ══════════════════════════" + RESET);
        System.out.println("  1. Create board");
        System.out.println("  2. List boards");
        System.out.println("  3. Open board");
        System.out.println("  4. Delete board");
        System.out.println("  0. Exit");
        System.out.print(BOLD + "> " + RESET);

        return switch (readLine()) {
            case "1" -> { createBoardFlow(); yield true; }
            case "2" -> { listBoardsFlow(); yield true; }
            case "3" -> { openBoardFlow(); yield true; }
            case "4" -> { deleteBoardFlow(); yield true; }
            case "0" -> false;
            default  -> { System.out.println(RED + "Invalid option." + RESET); yield true; }
        };
    }

    private void showBoardMenu(Long boardId) {
        boolean inBoard = true;
        while (inBoard) {
            try {
                Board board = service.getBoard(boardId);
                printBoard(board);
                System.out.println();
                System.out.println(BOLD + CYAN + "═══ BOARD MENU ═════════════════════════" + RESET);
                System.out.println("  1. Create card");
                System.out.println("  2. Move card forward");
                System.out.println("  3. Cancel card");
                System.out.println("  4. Block card");
                System.out.println("  5. Unblock card");
                System.out.println("  6. Delete card");
                System.out.println("  0. Back to main menu");
                System.out.print(BOLD + "> " + RESET);

                switch (readLine()) {
                    case "1" -> createCardFlow(boardId);
                    case "2" -> moveCardFlow(boardId);
                    case "3" -> cancelCardFlow(boardId);
                    case "4" -> blockCardFlow(boardId);
                    case "5" -> unblockCardFlow(boardId);
                    case "6" -> deleteCardFlow(boardId);
                    case "0" -> inBoard = false;
                    default  -> System.out.println(RED + "Invalid option." + RESET);
                }
            } catch (EntityNotFoundException e) {
                System.out.println(RED + "Board not found." + RESET);
                inBoard = false;
            } catch (Exception e) {
                System.out.println(RED + "Error: " + e.getMessage() + RESET);
            }
        }
    }

    // ── Board flows ───────────────────────────

    private void createBoardFlow() {
        System.out.print("Board name: ");
        String name = readLine();
        if (name.isBlank()) { System.out.println(RED + "Name cannot be blank." + RESET); return; }

        // Create default columns
        List<BoardColumn> cols = List.of(
                new BoardColumn(null, "To Do",       0, BoardColumnKindEnum.INITIAL),
                new BoardColumn(null, "In Progress", 1, BoardColumnKindEnum.PENDING),
                new BoardColumn(null, "Review",      2, BoardColumnKindEnum.PENDING),
                new BoardColumn(null, "Done",        3, BoardColumnKindEnum.FINAL),
                new BoardColumn(null, "Cancelled",   4, BoardColumnKindEnum.CANCEL)
        );

        try {
            Board board = service.createBoard(name, cols);
            System.out.println(GREEN + "✔ Board '" + board.getName()
                    + "' created with id=" + board.getId() + RESET);
        } catch (Exception e) {
            System.out.println(RED + "Failed: " + e.getMessage() + RESET);
        }
    }

    private void listBoardsFlow() {
        try {
            List<Board> boards = service.listBoards();
            if (boards.isEmpty()) {
                System.out.println(YELLOW + "No boards found." + RESET);
                return;
            }
            System.out.println(BOLD + "\n  ID   Name" + RESET);
            System.out.println("  ─────────────────────────");
            boards.forEach(b ->
                    System.out.printf("  %-4d %s%n", b.getId(), b.getName()));
        } catch (Exception e) {
            System.out.println(RED + "Error: " + e.getMessage() + RESET);
        }
    }

    private void openBoardFlow() {
        System.out.print("Board ID: ");
        Long id = readLong();
        if (id == null) return;
        showBoardMenu(id);
    }

    private void deleteBoardFlow() {
        System.out.print("Board ID to delete: ");
        Long id = readLong();
        if (id == null) return;
        try {
            service.deleteBoard(id);
            System.out.println(GREEN + "✔ Board #" + id + " deleted." + RESET);
        } catch (Exception e) {
            System.out.println(RED + "Error: " + e.getMessage() + RESET);
        }
    }

    // ── Card flows ────────────────────────────

    private void createCardFlow(Long boardId) throws SQLException {
        System.out.print("Card title: ");
        String title = readLine();
        System.out.print("Description (optional): ");
        String desc = readLine();
        Card card = service.createCard(boardId, title, desc);
        System.out.println(GREEN + "✔ Card '" + card.getTitle() + "' created (id=" + card.getId() + ")" + RESET);
    }

    private void moveCardFlow(Long boardId) throws SQLException {
        System.out.print("Card ID: ");
        Long id = readLong();
        if (id == null) return;
        try {
            Card card = service.moveCardForward(boardId, id);
            System.out.println(GREEN + "✔ Card moved to column: " + card.getColumn().getName() + RESET);
        } catch (CardBlockedException | InvalidBoardOperationException e) {
            System.out.println(RED + "⚠ " + e.getMessage() + RESET);
        }
    }

    private void cancelCardFlow(Long boardId) throws SQLException {
        System.out.print("Card ID: ");
        Long id = readLong();
        if (id == null) return;
        service.cancelCard(boardId, id);
        System.out.println(GREEN + "✔ Card cancelled." + RESET);
    }

    private void blockCardFlow(Long boardId) throws SQLException {
        System.out.print("Card ID: ");
        Long id = readLong();
        if (id == null) return;
        System.out.print("Block reason: ");
        String reason = readLine();
        try {
            service.blockCard(boardId, id, reason);
            System.out.println(YELLOW + "⊘ Card #" + id + " blocked." + RESET);
        } catch (InvalidBoardOperationException e) {
            System.out.println(RED + "⚠ " + e.getMessage() + RESET);
        }
    }

    private void unblockCardFlow(Long boardId) throws SQLException {
        System.out.print("Card ID: ");
        Long id = readLong();
        if (id == null) return;
        try {
            service.unblockCard(boardId, id);
            System.out.println(GREEN + "✔ Card #" + id + " unblocked." + RESET);
        } catch (InvalidBoardOperationException e) {
            System.out.println(RED + "⚠ " + e.getMessage() + RESET);
        }
    }

    private void deleteCardFlow(Long boardId) throws SQLException {
        System.out.print("Card ID: ");
        Long id = readLong();
        if (id == null) return;
        service.deleteCard(boardId, id);
        System.out.println(GREEN + "✔ Card #" + id + " deleted." + RESET);
    }

    // ── Display helpers ───────────────────────

    private void printBanner() {
        System.out.println(BOLD + CYAN + """

          ╔═══════════════════════════════════════╗
          ║        K A N B A N   B O A R D        ║
          ║           DIO Challenge 🚀             ║
          ╚═══════════════════════════════════════╝
        """ + RESET);
    }

    private void printBoard(Board board) {
        System.out.println();
        System.out.println(BOLD + "Board: " + CYAN + board.getName()
                + GRAY + "  (id=" + board.getId() + ")" + RESET);
        System.out.println();

        for (BoardColumn col : board.getColumns()) {
            String kindColor = switch (col.getKind()) {
                case INITIAL -> BLUE;
                case PENDING -> YELLOW;
                case FINAL   -> GREEN;
                case CANCEL  -> RED;
            };
            System.out.println(kindColor + BOLD + "  ┌─ " + col.getName()
                    + " [" + col.getKind() + "] ─────────────────" + RESET);

            if (col.getCards().isEmpty()) {
                System.out.println(GRAY + "  │  (empty)" + RESET);
            } else {
                for (Card card : col.getCards()) {
                    String blockMark = card.isBlocked()
                            ? RED + " ⊘ BLOCKED: " + card.getBlockReason() + RESET
                            : "";
                    System.out.printf("  │  %s#%-3d %s%s%n",
                            BOLD, card.getId(), RESET + card.getTitle(), blockMark);
                    if (card.getDescription() != null && !card.getDescription().isBlank()) {
                        System.out.println(GRAY + "  │       " + card.getDescription() + RESET);
                    }
                }
            }
            System.out.println(kindColor + "  └────────────────────────────────────" + RESET);
        }
    }

    // ── Input helpers ─────────────────────────

    private String readLine() {
        try { return scanner.nextLine().trim(); }
        catch (Exception e) { return ""; }
    }

    private Long readLong() {
        try {
            long v = Long.parseLong(readLine());
            return v;
        } catch (NumberFormatException e) {
            System.out.println(RED + "Invalid number." + RESET);
            return null;
        }
    }
}
