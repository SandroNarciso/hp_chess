package com.mycompany.hp_chess;

import com.mycompany.hp_chess.view.BoardView;
import com.mycompany.hp_chess.model.Board;
import com.mycompany.hp_chess.controller.GameController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {

        Board board = new Board();
        BoardView boardView = new BoardView(board);

        GameController controller = new GameController(board, boardView);

        Scene scene = new Scene(boardView.getRoot(), 960, 960);
        stage.setTitle("Wizard Chess");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}