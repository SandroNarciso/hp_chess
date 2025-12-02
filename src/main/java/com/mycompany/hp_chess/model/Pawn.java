/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hp_chess.model;

/**
 *
 * @author sandr
 */

public class Pawn extends Piece {

    public Pawn(Color color) {
        super(color, PieceType.PAWN);
    }

    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        int direction = getColor() == Color.WHITE ? -1 : 1;
        int dr = to.getRow() - from.getRow();
        int dc = to.getCol() - from.getCol();

        Piece target = board.getPiece(to);

        // Movimento in avanti
        if (dc == 0 && dr == direction && target == null) {
            return true;
        }

        // Movimento iniziale di 2 caselle
        if (dc == 0 && dr == 2 * direction && target == null) {
            int intermediateRow = from.getRow() + direction;
            if (board.getPiece(new Position(intermediateRow, from.getCol())) == null) {
                return true;
            }
        }

        // Cattura diagonale
        if (Math.abs(dc) == 1 && dr == direction && target != null && target.getColor() != getColor()) {
            return true;
        }

        return false;
    }
}
