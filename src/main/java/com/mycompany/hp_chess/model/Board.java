/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hp_chess.model;

/**
 *
 * @author sandr
 */

//Una matrice 8×8 di pezzi, più un metodo per piazzare e muovere
public class Board {

    private Piece[][] grid;

    public Board() {
        grid = new Piece[8][8];
        initialize();
    }

    public Piece getPiece(Position pos) {
        return grid[pos.getRow()][pos.getCol()];
    }

    public void setPiece(Position pos, Piece piece) {
        grid[pos.getRow()][pos.getCol()] = piece;
    }

    public void movePiece(Position from, Position to) {
    Piece piece = getPiece(from);
    setPiece(to, piece);
    setPiece(from, null);
    if (piece != null) {
        piece.setMoved(true); // segna come mosso
    }
}

    // Verifica traiettoria libera (Torre, Alfiere, Regina)
    public boolean isPathClear(Position from, Position to, Color color) {
        int dr = Integer.signum(to.getRow() - from.getRow());
        int dc = Integer.signum(to.getCol() - from.getCol());

        int r = from.getRow() + dr;
        int c = from.getCol() + dc;

        while (r != to.getRow() || c != to.getCol()) {
            if (grid[r][c] != null) return false;
            r += dr;
            c += dc;
        }

        Piece target = grid[to.getRow()][to.getCol()];
        return target == null || target.getColor() != color;
    }

    // Setup iniziale scacchiera
    private void initialize() {
        
        // PEDONI
        for (int c = 0; c < 8; c++) {
            grid[1][c] = new Pawn(Color.BLACK); //Le righe 0–1 sono pezzi neri, 6–7 pezzi bianchi, i pedoni sono piazzati in riga 1 (neri) e 6 (bianchi)
            grid[6][c] = new Pawn(Color.WHITE);
        }

        // TORRI
        grid[0][0] = new Rook(Color.BLACK);
        grid[0][7] = new Rook(Color.BLACK);
        grid[7][0] = new Rook(Color.WHITE);
        grid[7][7] = new Rook(Color.WHITE);

        // CAVALLI
        grid[0][1] = new Knight(Color.BLACK);
        grid[0][6] = new Knight(Color.BLACK);
        grid[7][1] = new Knight(Color.WHITE);
        grid[7][6] = new Knight(Color.WHITE);

        // ALFIERI
        grid[0][2] = new Bishop(Color.BLACK);
        grid[0][5] = new Bishop(Color.BLACK);
        grid[7][2] = new Bishop(Color.WHITE);
        grid[7][5] = new Bishop(Color.WHITE);

        // REGINE
        grid[0][3] = new Queen(Color.BLACK);
        grid[7][3] = new Queen(Color.WHITE);

        // RE
        grid[0][4] = new King(Color.BLACK);
        grid[7][4] = new King(Color.WHITE);

        // Le altre caselle rimangono null (vuote)
        
    }
    
public Board copy() {
    Board copy = new Board();

    // Ricrea la griglia senza chiamare initialize()
    copy.grid = new Piece[8][8];

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = this.grid[r][c];

                if (p != null) {
                    Piece newPiece = null;

                    switch (p.getType()) {
                        case PAWN:
                            newPiece = new Pawn(p.getColor());
                            break;
                        case ROOK:
                            newPiece = new Rook(p.getColor());
                            break;
                        case KNIGHT:
                            newPiece = new Knight(p.getColor());
                            break;
                        case BISHOP:
                            newPiece = new Bishop(p.getColor());
                            break;
                        case QUEEN:
                            newPiece = new Queen(p.getColor());
                            break;
                        case KING:
                            newPiece = new King(p.getColor());
                            break;
                    }

                    // Mantieni lo stato "ha già mosso"
                    newPiece.setMoved(p.hasMoved());

                    copy.grid[r][c] = newPiece;

                } else {
                    copy.grid[r][c] = null;
                }
            }
        }

    return copy;
}

    public Position findKing(Color color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getType() == PieceType.KING && p.getColor() == color) {
                    return new Position(r, c);
                }
            }
        }
        return null;
    }

    public boolean isInCheck(Color color) {
        Position kingPos = findKing(color);
        if (kingPos == null) return false;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() != color) {
                    if (p.isValidMove(new Position(r, c), kingPos, this)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    // Controlla se una casella è minacciata da pezzi di colore opposto
    public boolean isSquareAttacked(Position pos, Color byColor) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == byColor) {
                    if (p.isValidMove(new Position(r, c), pos, this)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    public boolean canCastle(Position kingPos, Position rookPos) {
        Piece king = getPiece(kingPos);
        Piece rook = getPiece(rookPos);

        if (!(king instanceof King) || !(rook instanceof Rook)) return false;
        if (king.hasMoved() || rook.hasMoved()) return false;

        int row = kingPos.getRow();
        int startCol = kingPos.getCol();
        int endCol = rookPos.getCol();
        int dir = endCol > startCol ? 1 : -1;

        // Caselle tra re e torre devono essere libere
        for (int c = startCol + dir; c != endCol; c += dir) {
            if (grid[row][c] != null) return false;
        }

        // Re non deve essere in scacco
        if (isInCheck(king.getColor())) return false;

        // Caselle attraversate non devono essere sotto attacco
        for (int c = startCol; c != startCol + 2*dir; c += dir) {
            Position step = new Position(row, c);
            if (isSquareAttacked(step, king.getColor() == Color.WHITE ? Color.BLACK : Color.WHITE)) {
                return false;
            }
        }

        return true;
    }
    
    public boolean isCheckmate(Color color) {
        // Controlla se il re è in scacco
        if (!isInCheck(color)) return false;

        // Cicla su tutti i pezzi del colore
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == color) {
                    Position from = new Position(r, c);
                    // Prova tutte le mosse possibili
                    for (int r2 = 0; r2 < 8; r2++) {
                        for (int c2 = 0; c2 < 8; c2++) {
                            Position to = new Position(r2, c2);
                            if (p.isValidMove(from, to, this)) {
                                Board copy = this.copy();
                                copy.movePiece(from, to);
                                if (!copy.isInCheck(color)) {
                                    // Esiste una mossa legale, non è matto
                                    return false;
                                }
                            }
                        }
                    }
                }
            }
        }

        // Nessuna mossa legale: scacco matto
        return true;
    }
}

