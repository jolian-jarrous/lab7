package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

import java.io.IOException;
import java.util.Random;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import il.cshaifasweng.OCSFMediatorExample.entities.GameStart;
import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;

/**
 * Tic-Tac-Toe server. Manages one game between two players:
 * pairs them up, randomly assigns X / O and who starts, validates moves,
 * keeps the board, detects win / draw and updates both players.
 */
public class SimpleServer extends AbstractServer {

	private ConnectionToClient playerX = null;
	private ConnectionToClient playerO = null;
	private ConnectionToClient pendingFirst = null; // first player, waiting for a second

	private final String[][] board = new String[3][3];
	private String currentTurn = "X"; // "X" or "O"
	private boolean gameActive = false;

	public SimpleServer(int port) {
		super(port);
	}

	@Override
	protected synchronized void handleMessageFromClient(Object msg, ConnectionToClient client) {
		try {
			if (msg instanceof Move) {
				handleMove((Move) msg, client);
			} else if (msg instanceof String) {
				String s = (String) msg;
				if (s.startsWith("add client")) {
					addPlayer(client);
				} else if (s.startsWith("remove client")) {
					removePlayer(client);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/** A client wants to join the game. */
	private void addPlayer(ConnectionToClient client) throws IOException {
		if (playerX != null && playerO != null) {
			client.sendToClient(new GameMessage("Game is full. Please try again later.", false));
			return;
		}
		if (pendingFirst == null) {
			pendingFirst = client;
			client.sendToClient(new GameMessage("Waiting for another player to join...", false));
			System.out.println("Player joined, waiting for a second player.");
		} else if (pendingFirst != client) {
			startGame(pendingFirst, client);
			pendingFirst = null;
		}
	}

	/** Randomly assign X / O and who starts, then tell both players. */
	private void startGame(ConnectionToClient a, ConnectionToClient b) throws IOException {
		Random rnd = new Random();
		boolean aIsX = rnd.nextBoolean();
		playerX = aIsX ? a : b;
		playerO = aIsX ? b : a;
		clearBoard();
		currentTurn = rnd.nextBoolean() ? "X" : "O";
		gameActive = true;

		playerX.sendToClient(new GameStart("X", currentTurn.equals("X")));
		playerO.sendToClient(new GameStart("O", currentTurn.equals("O")));
		System.out.println("Game started. First turn: " + currentTurn);
	}

	/** A player made a move. Validate, apply, check result, update both. */
	private void handleMove(Move move, ConnectionToClient client) throws IOException {
		if (!gameActive) {
			return;
		}
		String symbol = symbolOf(client);
		if (symbol == null || !symbol.equals(currentTurn)) {
			client.sendToClient(new GameMessage("It is not your turn.", false));
			return;
		}
		int row = move.getRow(), col = move.getCol();
		if (row < 0 || row > 2 || col < 0 || col > 2 || board[row][col] != null) {
			client.sendToClient(new GameMessage("That cell is not available.", false));
			return;
		}

		board[row][col] = symbol;

		String winner = isWin(symbol) ? symbol : null;
		boolean draw = (winner == null) && isBoardFull();
		if (winner == null && !draw) {
			currentTurn = symbol.equals("X") ? "O" : "X";
		}

		sendUpdate(playerX, "X", row, col, symbol, winner, draw);
		sendUpdate(playerO, "O", row, col, symbol, winner, draw);

		if (winner != null || draw) {
			gameActive = false;
			System.out.println("Game over. " + (winner != null ? winner + " wins." : "Draw."));
		}
	}

	/** Send one GameUpdate tailored to a given recipient. */
	private void sendUpdate(ConnectionToClient conn, String recipientSymbol,
							int row, int col, String placed, String winner, boolean draw) throws IOException {
		if (conn == null) return;
		String result;
		boolean yourTurn = false;
		if (winner != null) {
			result = winner.equals(recipientSymbol) ? "WIN" : "LOSE";
		} else if (draw) {
			result = "DRAW";
		} else {
			result = "NONE";
			yourTurn = currentTurn.equals(recipientSymbol);
		}
		conn.sendToClient(new GameUpdate(row, col, placed, yourTurn, result));
	}

	/** A player left: tell the other one and reset so a new game can start. */
	private void removePlayer(ConnectionToClient client) throws IOException {
		if (client == pendingFirst) {
			pendingFirst = null;
			return;
		}
		if (client == playerX || client == playerO) {
			ConnectionToClient other = (client == playerX) ? playerO : playerX;
			gameActive = false;
			playerX = null;
			playerO = null;
			clearBoard();
			if (other != null) {
				other.sendToClient(new GameMessage("Your opponent left. Waiting for a new player...", true));
				pendingFirst = other; // the remaining player waits for a new opponent
			}
		}
	}

	private String symbolOf(ConnectionToClient client) {
		if (client == playerX) return "X";
		if (client == playerO) return "O";
		return null;
	}

	private void clearBoard() {
		for (int r = 0; r < 3; r++)
			for (int c = 0; c < 3; c++)
				board[r][c] = null;
	}

	private boolean isBoardFull() {
		for (int r = 0; r < 3; r++)
			for (int c = 0; c < 3; c++)
				if (board[r][c] == null) return false;
		return true;
	}

	/** Does `symbol` have 3 in a row anywhere? */
	private boolean isWin(String symbol) {
		for (int i = 0; i < 3; i++) {
			if (symbol.equals(board[i][0]) && symbol.equals(board[i][1]) && symbol.equals(board[i][2])) return true;
			if (symbol.equals(board[0][i]) && symbol.equals(board[1][i]) && symbol.equals(board[2][i])) return true;
		}
		if (symbol.equals(board[0][0]) && symbol.equals(board[1][1]) && symbol.equals(board[2][2])) return true;
		if (symbol.equals(board[0][2]) && symbol.equals(board[1][1]) && symbol.equals(board[2][0])) return true;
		return false;
	}
}