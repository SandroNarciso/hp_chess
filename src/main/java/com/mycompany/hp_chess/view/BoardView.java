/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hp_chess.view;

/**
 *
 * @author sandr
 */

//responsabile della visualizzazione grafica della scacchiera e dei pezzi

import com.mycompany.hp_chess.model.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;

public class BoardView {

    private GridPane root;
    private Board board;

    public BoardView(Board board) {
        this.board = board;
        root = new GridPane();
        root.setGridLinesVisible(true);
        root.setPrefSize(960, 960);

        drawBoard();
    }

    public BoardView() {
        this(new Board());
    }

    private void drawBoard() {
        root.getChildren().clear();

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                StackPane square = new StackPane(); //singola casella della scacchiera
                square.setPrefSize(120, 120);

                // Colore alternato delle caselle (chiaro/scuro) tramite CSS
                if ((r + c) % 2 == 0)
                    square.setStyle("-fx-background-color: #f0d9b5;");
                else
                    square.setStyle("-fx-background-color: #b58863;");

                // Aggiungi pezzo se presente nella Board
                Piece piece = board.getPiece(new Position(r, c));
                if (piece != null) {
                    Label label = new Label(pieceSymbol(piece));
                    label.setStyle("-fx-font-size: 60px;");
                    square.getChildren().add(label);
                }

                root.add(square, c, r);
            }
        }
    }

    // Restituisce il simbolo Unicode per il pezzo
    private String pieceSymbol(Piece piece) {
        switch (piece.getType()) {
            case PAWN:   return piece.getColor() == com.mycompany.hp_chess.model.Color.WHITE ? "♙" : "♟";
            case ROOK:   return piece.getColor() == com.mycompany.hp_chess.model.Color.WHITE ? "♖" : "♜";
            case KNIGHT: return piece.getColor() == com.mycompany.hp_chess.model.Color.WHITE ? "♘" : "♞";
            case BISHOP: return piece.getColor() == com.mycompany.hp_chess.model.Color.WHITE ? "♗" : "♝";
            case QUEEN:  return piece.getColor() == com.mycompany.hp_chess.model.Color.WHITE ? "♕" : "♛";
            case KING:   return piece.getColor() == com.mycompany.hp_chess.model.Color.WHITE ? "♔" : "♚";
            default:     return "?";
        }
    }

    public GridPane getRoot() {
        return root;
    }

    // Aggiorna la visualizzazione (da chiamare dopo ogni mossa)
    public void refresh() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                StackPane square = (StackPane) root.getChildren().get(r * 8 + c);
                square.getChildren().clear(); // rimuove solo i pezzi

                Piece piece = board.getPiece(new Position(r, c));
                if (piece != null) {
                    Label label = new Label(pieceSymbol(piece));
                    label.setStyle("-fx-font-size: 60px;");
                    square.getChildren().add(label);
                }
            }
        }
    }
}
