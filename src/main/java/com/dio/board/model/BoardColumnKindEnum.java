package com.dio.board.model;

/**
 * Defines the three required column types for every board.
 * <ul>
 *   <li>INITIAL  – where new cards are created (exactly 1 per board)</li>
 *   <li>FINAL    – completion column (exactly 1 per board)</li>
 *   <li>CANCEL   – cancelled/rejected column (exactly 1 per board)</li>
 *   <li>PENDING  – any intermediate workflow column (0 or more)</li>
 * </ul>
 */
public enum BoardColumnKindEnum {
    INITIAL,
    PENDING,
    FINAL,
    CANCEL;

    public boolean isInitial()  { return this == INITIAL; }
    public boolean isFinal()    { return this == FINAL;   }
    public boolean isCancel()   { return this == CANCEL;  }
    public boolean isPending()  { return this == PENDING; }
}
