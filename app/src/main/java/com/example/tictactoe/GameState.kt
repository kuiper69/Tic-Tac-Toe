package com.example.tictactoe

/**
 * Represents the state of the Tic-Tac-Toe game
 */
data class GameState(
    val board: List<List<String>> = List(3) { List(3) { "" } },
    val currentPlayer: String = "X", // X always goes first (human)
    val winner: String? = null,
    val isDraw: Boolean = false,
    val isGameOver: Boolean = false,
    val winningLine: WinningLine? = null
)

/**
 * Represents a winning line (row, column, or diagonal)
 */
data class WinningLine(
    val positions: List<Pair<Int, Int>>,
    val type: String // "row", "column", "diagonal"
)

/**
 * Game difficulty levels
 */
enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}