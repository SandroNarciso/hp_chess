/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hp_chess.model;

/**
 *
 * @author sandr
 */

public class Knight extends Piece {

    public Knight(Color color) {
        super(color, PieceType.KNIGHT);
    }

    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        int dr = Math.abs(to.getRow() - from.getRow());
        int dc = Math.abs(to.getCol() - from.getCol());

        // Movimento a L: 2+1 o 1+2
        if ((dr == 2 && dc == 1) || (dr == 1 && dc == 2)) {
            Piece target = board.getPiece(to);
            return target == null || target.getColor() != getColor();
        }

        return false;
    }
}
