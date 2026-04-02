package org.example.games.connect4.core.model;

import java.util.Arrays;

public final class Connect4State {

    public static final int ROWS = 6;
    public static final int COLUMNS = 7;

    private final Connect4Cell[][] board;
    private Connect4Cell currentPlayer;
    private Connect4Cell winner;
    private boolean draw;

    public Connect4State() {
        this.board = new Connect4Cell[ROWS][COLUMNS];
        for (Connect4Cell[] row : board) {
            Arrays.fill(row, Connect4Cell.EMPTY);
        }
        this.currentPlayer = Connect4Cell.RED;
        this.winner = Connect4Cell.EMPTY;
    }

    public Connect4Cell currentPlayer() {
        return currentPlayer;
    }

    public Connect4Cell winner() {
        return winner;
    }

    public boolean draw() {
        return draw;
    }

    public boolean finished() {
        return winner != Connect4Cell.EMPTY || draw;
    }

    public Connect4Cell cellAt(int row, int column) {
        return board[row][column];
    }

    public int playColumn(int column) {
        if (column < 0 || column >= COLUMNS) {
            throw new IllegalArgumentException("Column out of range");
        }
        if (finished()) {
            throw new IllegalStateException("Game is already finished");
        }
        for (int row = ROWS - 1; row >= 0; row--) {
            if (board[row][column] == Connect4Cell.EMPTY) {
                board[row][column] = currentPlayer;
                if (hasConnectFour(row, column)) {
                    winner = currentPlayer;
                } else if (boardFull()) {
                    draw = true;
                } else {
                    currentPlayer = currentPlayer.nextPlayer();
                }
                return row;
            }
        }
        throw new IllegalStateException("Column is full");
    }

    private boolean boardFull() {
        for (int column = 0; column < COLUMNS; column++) {
            if (board[0][column] == Connect4Cell.EMPTY) {
                return false;
            }
        }
        return true;
    }

    private boolean hasConnectFour(int row, int column) {
        Connect4Cell cell = board[row][column];
        return countConnected(row, column, 0, 1, cell) >= 4
                || countConnected(row, column, 1, 0, cell) >= 4
                || countConnected(row, column, 1, 1, cell) >= 4
                || countConnected(row, column, 1, -1, cell) >= 4;
    }

    private int countConnected(int row, int column, int rowDelta, int columnDelta, Connect4Cell cell) {
        return 1 + countDirection(row, column, rowDelta, columnDelta, cell)
                + countDirection(row, column, -rowDelta, -columnDelta, cell);
    }

    private int countDirection(int row, int column, int rowDelta, int columnDelta, Connect4Cell cell) {
        int total = 0;
        int nextRow = row + rowDelta;
        int nextColumn = column + columnDelta;
        while (nextRow >= 0 && nextRow < ROWS && nextColumn >= 0 && nextColumn < COLUMNS
                && board[nextRow][nextColumn] == cell) {
            total++;
            nextRow += rowDelta;
            nextColumn += columnDelta;
        }
        return total;
    }
}
