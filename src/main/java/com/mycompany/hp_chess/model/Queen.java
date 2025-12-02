/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hp_chess.model;

/**
 *
 * @author sandr
 */

public class Queen extends Piece {

    public Queen(Color color) {
        super(color, PieceType.QUEEN);
    }

    @Override
    public boolean isValidMove(Position from, Position to, Board board) {
        int dr = to.getRow() - from.getRow();
        int dc = to.getCol() - from.getCol();

        if (dr == 0 || dc == 0 || Math.abs(dr) == Math.abs(dc)) {
            return board.isPathClear(from, to, getColor());
        }
        //creeremo un metodo helper in Board chiamato isPathClear per controllare che la traiettoria tra from e to sia libera

        return false;
    }
}