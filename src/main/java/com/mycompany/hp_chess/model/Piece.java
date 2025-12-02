/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hp_chess.model;

/**
 *
 * @author sandr
 */

//Ogni pezzo (Re, Regina …) sarà una sottoclasse.
public abstract class Piece {
    private final Color color;
    private final PieceType type;
    private boolean moved = false; // per arrocco

    public Piece(Color color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    public Color getColor() {
        return color;
    }

    public PieceType getType() {
        return type;
    }


    public void setMoved(boolean moved) {
        this.moved = moved;
}
    
    public boolean isMoved() { return moved; } // per arrocco
    
        
    public boolean hasMoved() {
        return moved;
    }

    // Da sovrascrivere in ogni pezzo per calcolare le mosse possibili
    public abstract boolean isValidMove(Position from, Position to, Board board);
    
}
