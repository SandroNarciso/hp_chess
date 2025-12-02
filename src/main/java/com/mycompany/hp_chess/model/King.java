/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hp_chess.model;

/**
 *
 * @author sandr
 */

public class King extends Piece {

    public King(Color color) {
        super(color, PieceType.KING);
    }

    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        int dr = Math.abs(to.getRow() - from.getRow());
        int dc = Math.abs(to.getCol() - from.getCol());

        // Movimento normale di 1 casella
        if (dr <= 1 && dc <= 1) {
            Piece target = board.getPiece(to);
            return target == null || target.getColor() != getColor();
        }

        // Movimento speciale: arrocco (2 caselle orizzontali)
        if (dr == 0 && dc == 2) {
            int row = from.getRow();
            int dir = (to.getCol() - from.getCol() > 0) ? 1 : -1;
            int rookCol = (dir == 1) ? 7 : 0;

            Piece rook = board.getPiece(new Position(row, rookCol));
            if (!(rook instanceof Rook)) return false;
            if (hasMoved() || rook.hasMoved()) return false;

            // Caselle tra re e torre devono essere libere
            for (int c = from.getCol() + dir; c != rookCol; c += dir) {
                if (board.getPiece(new Position(row, c)) != null) return false;
            }

            // Re non deve essere in scacco prima e durante l’arrocco
            if (board.isInCheck(getColor())) return false;
            for (int c = from.getCol() + dir; c != to.getCol() + dir; c += dir) {
                Position step = new Position(row, c);
                if (board.isSquareAttacked(step, getColor() == Color.WHITE ? Color.BLACK : Color.WHITE)) {
                    return false;
                }
            }

            return true;
        }

        return false;
    }
}
