/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hp_chess.controller;

/**
 *
 * @author sandr
 */

import com.mycompany.hp_chess.model.*;
import com.mycompany.hp_chess.view.BoardView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

public class GameController {

    private Board board;
    private BoardView boardView;
    private Position selected;
    private Color currentTurn;

    public GameController(Board board, BoardView boardView) {
        this.board = board;
        this.boardView = boardView;
        this.selected = null;
        currentTurn = Color.WHITE; // il bianco muove per primo

        attachHandlers();
    }

    // Associa click handler a tutte le caselle
    private void attachHandlers() {
        for (javafx.scene.Node node : boardView.getRoot().getChildren()) {
            if (node instanceof StackPane) {
                StackPane square = (StackPane) node;

                // Ottieni coordinate con default a 0 se null
                Integer colIndex = GridPane.getColumnIndex(square);
                Integer rowIndex = GridPane.getRowIndex(square);
                int col = colIndex == null ? 0 : colIndex;
                int row = rowIndex == null ? 0 : rowIndex;

                Position pos = new Position(row, col);

                square.setOnMouseClicked(e -> handleClick(pos));
            }
        }
    }

    // Gestione click sulla scacchiera
    private void handleClick(Position pos) {
        Piece piece = board.getPiece(pos);

        // Prima selezione: solo pezzi del turno corrente
        if (selected == null) {
            if (piece != null && piece.getColor() == currentTurn) {
                selected = pos;
                highlightSquare(pos, true);
            }
            return;
        }

        Piece moving = board.getPiece(selected);
        if (moving == null || moving.getColor() != currentTurn) {
            highlightSquare(selected, false);
            selected = null;
            return;
        }

        // Controllo mossa valida
        if (moving.isValidMove(selected, pos, board)) {

            // Simula mossa per verificare scacco
            Board testBoard = board.copy();
            testBoard.movePiece(selected, pos);

            if (!testBoard.isInCheck(currentTurn)) {

                Piece captured = board.getPiece(pos); // pezzo catturato (se presente)

                // Arrocco
                if (moving instanceof King && Math.abs(pos.getCol() - selected.getCol()) == 2) {
                    int row = selected.getRow();
                    int dir = (pos.getCol() - selected.getCol() > 0) ? 1 : -1;

                    // Stampa arrocco in notazione algebrica
                    System.out.println(dir == 1 ? "O-O" : "O-O-O");

                    // Sposta il re
                    board.movePiece(selected, pos);

                    // Sposta la torre
                    int rookFromCol = (dir == 1) ? 7 : 0;
                    int rookToCol   = pos.getCol() - dir;
                    board.movePiece(new Position(row, rookFromCol), new Position(row, rookToCol));

                } else {
                    // Mossa normale
                    board.movePiece(selected, pos);

                    // Stampa notazione algebrica
                    System.out.println(moveToAlgebraic(selected, pos, moving, captured));
                }

                // Aggiorna turno
                currentTurn = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;
                boardView.refresh();

                // Controllo scacco / scacco matto per il giocatore che deve muovere adesso
                if (board.isInCheck(currentTurn)) {
                    if (board.isCheckmate(currentTurn)) {
                        System.out.println(currentTurn + " è sotto scacco matto! Fine partita.");

                        // Evidenzia il re in rosso
                        highlightCheckmateKing(board.findKing(currentTurn));

                        // Mostra alert a video
                        javafx.application.Platform.runLater(() -> {
                            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                            alert.setTitle("Scacco Matto!");
                            alert.setHeaderText(null);
                            alert.setContentText(currentTurn + " è sotto scacco matto! Fine partita.");
                            alert.showAndWait();
                        });

                        // Blocca la scacchiera
                        for (javafx.scene.Node node : boardView.getRoot().getChildren()) {
                            node.setDisable(true);
                        }

                    } else {
                        System.out.println(currentTurn + " è sotto scacco!");
                    }
                }

            } else {
                System.out.println("Mossa illegale: lascia il re in scacco.");
            }
        }

        // Deseleziona e reset colori
        highlightSquare(selected, false);
        resetBoardColors();
        selected = null;
        boardView.refresh();
    }

    // Evidenzia la casella selezionata (opzionale)
   private void highlightSquare(Position pos, boolean highlight) {
        for (javafx.scene.Node node : boardView.getRoot().getChildren()) {
            if (node instanceof StackPane) {
                StackPane square = (StackPane) node;

                Integer colIndex = GridPane.getColumnIndex(square);
                Integer rowIndex = GridPane.getRowIndex(square);
                int col = colIndex == null ? 0 : colIndex;
                int row = rowIndex == null ? 0 : rowIndex;

                if (row == pos.getRow() && col == pos.getCol()) {
                    if (highlight) {
                        square.setStyle("-fx-background-color: lightblue;");

                        // Evidenzia caselle arrocco
                        Piece p = board.getPiece(pos);
                        if (p instanceof King && !p.hasMoved()) {
                            Position shortRook = new Position(row, 7);
                            Position longRook  = new Position(row, 0);

                            if (board.canCastle(pos, shortRook)) {
                                highlightArroccoCell(row, 6);
                            }
                            if (board.canCastle(pos, longRook)) {
                                highlightArroccoCell(row, 2);
                            }
                        }

                    } else {
                        // Ripristina colori scacchiera
                        if ((row + col) % 2 == 0)
                            square.setStyle("-fx-background-color: #f0d9b5;");
                        else
                            square.setStyle("-fx-background-color: #b58863;");
                    }
                    break;
                }
            }
        }
    }

    private void highlightArroccoCell(int row, int col) {
        for (javafx.scene.Node node : boardView.getRoot().getChildren()) {
            if (node instanceof StackPane) {
                StackPane square = (StackPane) node;
                Integer c = GridPane.getColumnIndex(square);
                Integer r = GridPane.getRowIndex(square);
                if ((r == null ? 0 : r) == row && (c == null ? 0 : c) == col) {
                    square.setStyle("-fx-background-color: red;");
                }
            }
        }
    }
    
    private void resetBoardColors() {
        for (javafx.scene.Node node : boardView.getRoot().getChildren()) {
            if (node instanceof StackPane) {
                StackPane square = (StackPane) node;
                Integer colIndex = GridPane.getColumnIndex(square);
                Integer rowIndex = GridPane.getRowIndex(square);
                int col = colIndex == null ? 0 : colIndex;
                int row = rowIndex == null ? 0 : rowIndex;

                if ((row + col) % 2 == 0)
                    square.setStyle("-fx-background-color: #f0d9b5;");
                else
                    square.setStyle("-fx-background-color: #b58863;");
            }
        }
    }
    
    // Metodo per notazione algebrica abbreviata
    private String moveToAlgebraic(Position from, Position to, Piece piece, Piece captured) {
        // Arrocco già gestito a parte
        if (piece.getType() == PieceType.KING && Math.abs(to.getCol() - from.getCol()) == 2) {
            return (to.getCol() == 6) ? "O-O" : "O-O-O";
        }

        StringBuilder sb = new StringBuilder();

        // Tipo del pezzo (vuoto per pedone)
        switch (piece.getType()) {
            case KING:
                sb.append("K");
                break;
            case QUEEN:
                sb.append("Q");
                break;
            case ROOK:
                sb.append("R");
                break;
            case BISHOP:
                sb.append("B");
                break;
            case KNIGHT:
                sb.append("N");
                break;
            case PAWN:
                // pedone: niente lettera
                break;
        }

        // Cattura
        if (captured != null) {
            if (piece.getType() == PieceType.PAWN) {
                sb.append((char) ('a' + from.getCol())); // pedone cattura indica colonna di partenza
            }
            sb.append("x");
        }

        // Destinazione
        sb.append((char) ('a' + to.getCol()));
        sb.append(8 - to.getRow());

        return sb.toString();
    }
    
    
// Evidenzia il re in scacco matto
    private void highlightCheckmateKing(Position kingPos) {
        for (javafx.scene.Node node : boardView.getRoot().getChildren()) {
            if (node instanceof StackPane) {
                StackPane square = (StackPane) node;
                Integer colIndex = GridPane.getColumnIndex(square);
                Integer rowIndex = GridPane.getRowIndex(square);
                int col = colIndex == null ? 0 : colIndex;
                int row = rowIndex == null ? 0 : rowIndex;
                if (row == kingPos.getRow() && col == kingPos.getCol()) {
                    square.setStyle("-fx-background-color: red;");
                }
            }
        }
    }
}