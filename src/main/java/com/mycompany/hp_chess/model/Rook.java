/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hp_chess.model;

/**
 *
 * @author sandr
 */

public class Rook extends Piece {
    public Rook(Color color) { super(color, PieceType.ROOK); }

    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        int dr = to.getRow() - from.getRow();
        int dc = to.getCol() - from.getCol();

        if (dr == 0 || dc == 0) {
            return board.isPathClear(from, to, getColor());
        }
        return false;
    }
}

