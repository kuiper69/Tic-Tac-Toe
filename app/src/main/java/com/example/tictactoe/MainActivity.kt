package com.example.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GameScreen()
                }
            }
        }
    }
}

@Composable
fun GameScreen() {
    var gameState by remember { mutableStateOf(GameState()) }
    var currentDifficulty by remember { mutableStateOf(Difficulty.EASY) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Title
        Text(
            text = "Misere Tic-Tac-Toe",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = "Getting 3 in a row makes you LOSE!",
            fontSize = 14.sp,
            color = Color.Red,
            modifier = Modifier.padding(top = 8.dp)
        )

        // Game Info
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Text(
                text = "Current Player: ${gameState.currentPlayer}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "Difficulty: ${currentDifficulty.name}",
                fontSize = 16.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Game Board
        GameBoard(
            gameState = gameState,
            onCellClick = { row, col ->
                if (!gameState.isGameOver && gameState.board[row][col].isEmpty()) {
                    gameState = GameLogic.makeMove(gameState, row, col)

                    // AI move if game not over and it's O's turn
                    if (!gameState.isGameOver && gameState.currentPlayer == "O") {
                        // Simple random move for now (we'll add Minimax later)
                        val availableMoves = GameLogic.getAvailableMoves(gameState.board)
                        if (availableMoves.isNotEmpty()) {
                            val randomMove = availableMoves.random()
                            gameState = GameLogic.makeMove(
                                gameState,
                                randomMove.first,
                                randomMove.second
                            )
                        }
                    }
                }
            }
        )

        // Game Status
        if (gameState.isGameOver) {
            GameOverMessage(
                winner = gameState.winner,
                isDraw = gameState.isDraw,
                winningLine = gameState.winningLine
            )
        }

        // Controls
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            // Reset Button
            Button(
                onClick = { gameState = GameLogic.resetGame() },
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(50.dp)
            ) {
                Text("Reset Game", fontSize = 16.sp)
            }

            // Difficulty Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DifficultyButton("Easy", currentDifficulty == Difficulty.EASY) {
                    currentDifficulty = Difficulty.EASY
                }
                DifficultyButton("Medium", currentDifficulty == Difficulty.MEDIUM) {
                    currentDifficulty = Difficulty.MEDIUM
                }
                DifficultyButton("Hard", currentDifficulty == Difficulty.HARD) {
                    currentDifficulty = Difficulty.HARD
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun GameBoard(
    gameState: GameState,
    onCellClick: (Int, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxWidth(0.9f)
    ) {
        for (row in 0..2) {
            Row(
                modifier = Modifier.weight(1f)
            ) {
                for (col in 0..2) {
                    Cell(
                        value = gameState.board[row][col],
                        isWinningCell = gameState.winningLine?.positions?.contains(Pair(row, col)) == true,
                        onClick = { onCellClick(row, col) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun Cell(
    value: String,
    isWinningCell: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .border(2.dp, Color.Black)
            .background(if (isWinningCell) Color(0xFFFFCDD2) else Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = if (value == "X") Color(0xFF2196F3) else Color(0xFFF44336)
        )
    }
}

@Composable
fun GameOverMessage(
    winner: String?,
    isDraw: Boolean,
    winningLine: WinningLine?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDraw) Color(0xFFFFF9C4) else Color(0xFFC8E6C9)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when {
                    isDraw -> "It's a Draw!"
                    winner == "X" -> "You Win! 🎉"
                    else -> "AI Wins!"
                },
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            if (winningLine != null) {
                Text(
                    text = "Winner by ${winningLine.type}",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun DifficultyButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primary
            else
                Color.Gray
        ),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(text, fontSize = 12.sp)
    }
}