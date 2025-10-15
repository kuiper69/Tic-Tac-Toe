package com.example.tictactoe

/**
 * Contains all game logic for Misere Tic-Tac-Toe
 * In Misere rules: Making 3 in a row LOSES the game
 */
object GameLogic {

    /**
     * Makes a move on the board
     * Returns updated GameState
     */
    fun makeMove(state: GameState, row: Int, col: Int): GameState {
        // Check if move is valid
        if (state.board[row][col].isNotEmpty() || state.isGameOver) {
            return state
        }

        // Create new board with the move
        val newBoard = state.board.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, cell ->
                if (r == row && c == col) state.currentPlayer else cell
            }
        }

        // Check for winner (remember: in Misere, making 3 in a row means you LOSE)
        val winningLine = checkWinner(newBoard)
        val winner = if (winningLine != null) {
            // The current player made 3 in a row, so they LOSE
            // The opponent wins
            if (state.currentPlayer == "X") "O" else "X"
        } else null

        // Check for draw
        val isDraw = winner == null && isBoardFull(newBoard)

        // Switch player
        val nextPlayer = if (state.currentPlayer == "X") "O" else "X"

        return state.copy(
            board = newBoard,
            currentPlayer = nextPlayer,
            winner = winner,
            isDraw = isDraw,
            isGameOver = winner != null || isDraw,
            winningLine = winningLine
        )
    }

    /**
     * Checks if there's a winning line (3 in a row)
     * Returns the WinningLine if found, null otherwise
     */
    fun checkWinner(board: List<List<String>>): WinningLine? {
        // Check rows
        for (row in 0..2) {
            if (board[row][0].isNotEmpty() &&
                board[row][0] == board[row][1] &&
                board[row][1] == board[row][2]) {
                return WinningLine(
                    positions = listOf(Pair(row, 0), Pair(row, 1), Pair(row, 2)),
                    type = "row"
                )
            }
        }

        // Check columns
        for (col in 0..2) {
            if (board[0][col].isNotEmpty() &&
                board[0][col] == board[1][col] &&
                board[1][col] == board[2][col]) {
                return WinningLine(
                    positions = listOf(Pair(0, col), Pair(1, col), Pair(2, col)),
                    type = "column"
                )
            }
        }

        // Check diagonal (top-left to bottom-right)
        if (board[0][0].isNotEmpty() &&
            board[0][0] == board[1][1] &&
            board[1][1] == board[2][2]) {
            return WinningLine(
                positions = listOf(Pair(0, 0), Pair(1, 1), Pair(2, 2)),
                type = "diagonal"
            )
        }

        // Check diagonal (top-right to bottom-left)
        if (board[0][2].isNotEmpty() &&
            board[0][2] == board[1][1] &&
            board[1][1] == board[2][0]) {
            return WinningLine(
                positions = listOf(Pair(0, 2), Pair(1, 1), Pair(2, 0)),
                type = "diagonal"
            )
        }

        return null
    }

    /**
     * Checks if the board is full
     */
    fun isBoardFull(board: List<List<String>>): Boolean {
        return board.all { row -> row.all { cell -> cell.isNotEmpty() } }
    }

    /**
     * Resets the game to initial state
     */
    fun resetGame(): GameState {
        return GameState()
    }

    /**
     * Gets available moves on the board
     */
    fun getAvailableMoves(board: List<List<String>>): List<Pair<Int, Int>> {
        val moves = mutableListOf<Pair<Int, Int>>()
        for (row in 0..2) {
            for (col in 0..2) {
                if (board[row][col].isEmpty()) {
                    moves.add(Pair(row, col))
                }
            }
        }
        return moves
    }
}