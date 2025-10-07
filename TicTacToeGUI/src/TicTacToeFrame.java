import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TicTacToeFrame extends JFrame {
    private JButton[][] buttons = new JButton[3][3];
    private char currentPlayer = 'X';
    private char[][] board = new char[3][3];
    private boolean gameOver = false;

    public TicTacToeFrame() {
        setTitle("Tic Tac Toe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 450);
        setLayout(new BorderLayout());

        JPanel boardPanel = new JPanel(new GridLayout(3, 3));
        ButtonListener listener = new ButtonListener();

        // Initialize buttons and board
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                buttons[row][col] = new JButton("");
                buttons[row][col].setFont(new Font("Arial", Font.BOLD, 60));
                buttons[row][col].addActionListener(listener);
                boardPanel.add(buttons[row][col]);
                board[row][col] = ' ';
            }
        }

        JButton quitButton = new JButton("Quit");
        quitButton.addActionListener(e -> System.exit(0));

        add(boardPanel, BorderLayout.CENTER);
        add(quitButton, BorderLayout.SOUTH);

        setVisible(true);
    }

    private class ButtonListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (gameOver) return;

            JButton clicked = (JButton) e.getSource();
            int row = -1, col = -1;

            // Find the button’s position
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (buttons[r][c] == clicked) {
                        row = r;
                        col = c;
                        break;
                    }
                }
            }

            // Check if square is already taken
            if (board[row][col] != ' ') {
                // 🚨 Show dialog until user acknowledges
                JOptionPane.showMessageDialog(
                        TicTacToeFrame.this,
                        "Illegal move! That square is already taken.\nPlease choose a different one.",
                        "Invalid Move",
                        JOptionPane.WARNING_MESSAGE
                );
                return; // Don't change player, don't continue turn
            }

            // Make the move
            board[row][col] = currentPlayer;
            clicked.setText(String.valueOf(currentPlayer));

            // Check for win or tie
            if (checkWin()) {
                JOptionPane.showMessageDialog(
                        TicTacToeFrame.this,
                        "Player " + currentPlayer + " wins!",
                        "Game Over",
                        JOptionPane.INFORMATION_MESSAGE
                );
                gameOver = true;
                promptPlayAgain();
                return;
            } else if (isTie()) {
                JOptionPane.showMessageDialog(
                        TicTacToeFrame.this,
                        "It's a tie!",
                        "Game Over",
                        JOptionPane.INFORMATION_MESSAGE
                );
                gameOver = true;
                promptPlayAgain();
                return;
            }


            // Switch player
            currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
        }
    }

    private boolean checkWin() {
        // Check rows, columns, diagonals
        for (int i = 0; i < 3; i++) {
            if (board[i][0] == currentPlayer &&
                    board[i][1] == currentPlayer &&
                    board[i][2] == currentPlayer)
                return true;
            if (board[0][i] == currentPlayer &&
                    board[1][i] == currentPlayer &&
                    board[2][i] == currentPlayer)
                return true;
        }
        if (board[0][0] == currentPlayer &&
                board[1][1] == currentPlayer &&
                board[2][2] == currentPlayer)
            return true;
        if (board[0][2] == currentPlayer &&
                board[1][1] == currentPlayer &&
                board[2][0] == currentPlayer)
            return true;
        return false;
    }

    private boolean isBoardFull() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == ' ') {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isTie() {
        // If someone already won, not a tie
        if (checkWin()) return false;

        // Check if any line (row, column, or diagonal) still has both symbols or all empty
        // If every possible line has both X and O, then no one can win => tie
        for (int i = 0; i < 3; i++) {
            // Check row
            if (lineStillWinnable(board[i][0], board[i][1], board[i][2])) return false;
            // Check column
            if (lineStillWinnable(board[0][i], board[1][i], board[2][i])) return false;
        }
        // Check diagonals
        if (lineStillWinnable(board[0][0], board[1][1], board[2][2])) return false;
        if (lineStillWinnable(board[0][2], board[1][1], board[2][0])) return false;

        // If we got here, no line can still be won => tie
        return true;
    }

    private boolean lineStillWinnable(char a, char b, char c) {
        // A line is still winnable if it doesn't contain *both* X and O
        return !(a == 'X' && (b == 'O' || c == 'O')) &&
                !(a == 'O' && (b == 'X' || c == 'X')) &&
                !(b == 'X' && c == 'O') &&
                !(b == 'O' && c == 'X');
    }


    private void promptPlayAgain() {
        int response = JOptionPane.showConfirmDialog(
                this,
                "Would you like to play again?",
                "Play Again",
                JOptionPane.YES_NO_OPTION
        );
        if (response == JOptionPane.YES_OPTION) {
            resetBoard();
        } else {
            System.exit(0);
        }
    }

    private void resetBoard() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c] = ' ';
                buttons[r][c].setText("");
            }
        }
        currentPlayer = 'X';
        gameOver = false;
    }
}
