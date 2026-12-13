package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import il.cshaifasweng.OCSFMediatorExample.entities.GameStart;
import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * The GUI controller. It subscribes to the EventBus and reacts to game events
 * posted by SimpleClient, updating the board on the JavaFX thread.
 */
public class PrimaryController {

	@FXML private TextField hostField;
	@FXML private TextField portField;
	@FXML private Button connectButton;
	@FXML private Label statusLabel;

	@FXML private Button b00, b01, b02, b10, b11, b12, b20, b21, b22;

	private Button[][] cells;
	private String mySymbol;
	private boolean myTurn = false;
	private boolean gameOver = false;

	@FXML
	public void initialize() {
		EventBus.getDefault().register(this);
		cells = new Button[][] { { b00, b01, b02 }, { b10, b11, b12 }, { b20, b21, b22 } };
		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 3; c++) {
				final int rr = r, cc = c;
				Button btn = cells[r][c];
				btn.setText(" ");
				btn.setDisable(true);
				btn.setOnAction(e -> onCellClicked(rr, cc));
			}
		}
		statusLabel.setText("Enter the server address and press Connect.");
	}

	/** Connect button: open the connection to the server from the GUI. */
	@FXML
	void connect() {
		String host = hostField.getText().trim();
		int port;
		try {
			port = Integer.parseInt(portField.getText().trim());
		} catch (NumberFormatException e) {
			port = 3000;
		}
		try {
			SimpleClient c = SimpleClient.getClient(host, port);
			c.openConnection();
			c.sendToServer("add client");
			connectButton.setDisable(true);
			hostField.setDisable(true);
			portField.setDisable(true);
			statusLabel.setText("Connected. Waiting for an opponent...");
		} catch (IOException e) {
			statusLabel.setText("Could not connect: " + e.getMessage());
		}
	}

	/** A board cell was clicked: if it is my turn, send the move to the server. */
	private void onCellClicked(int row, int col) {
		if (!myTurn || gameOver) {
			return;
		}
		if (!cells[row][col].getText().trim().isEmpty()) {
			return;
		}
		try {
			SimpleClient.getClient().sendToServer(new Move(row, col));
			myTurn = false;
			statusLabel.setText("Waiting for opponent...");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@Subscribe
	public void onGameStart(GameStart event) {
		Platform.runLater(() -> {
			mySymbol = event.getSymbol();
			myTurn = event.isYourTurn();
			gameOver = false;
			clearBoard();
			enableBoard(true);
			statusLabel.setText("You are " + mySymbol + ".  " + (myTurn ? "Your turn." : "Opponent's turn."));
		});
	}

	@Subscribe
	public void onGameUpdate(GameUpdate event) {
		Platform.runLater(() -> {
			cells[event.getRow()][event.getCol()].setText(event.getSymbol());
			String result = event.getResult();
			if ("NONE".equals(result)) {
				myTurn = event.isYourTurn();
				statusLabel.setText(myTurn ? "Your turn (" + mySymbol + ")." : "Opponent's turn.");
			} else {
				gameOver = true;
				myTurn = false;
				enableBoard(false);
				if ("WIN".equals(result)) {
					statusLabel.setText("You win!");
				} else if ("LOSE".equals(result)) {
					statusLabel.setText("You lose.");
				} else {
					statusLabel.setText("It's a draw.");
				}
			}
		});
	}

	@Subscribe
	public void onGameMessage(GameMessage event) {
		Platform.runLater(() -> {
			statusLabel.setText(event.getText());
			if (event.isResetBoard()) {
				clearBoard();
				enableBoard(false);
				gameOver = false;
				myTurn = false;
			}
		});
	}

	private void clearBoard() {
		for (Button[] row : cells)
			for (Button b : row)
				b.setText(" ");
	}

	private void enableBoard(boolean enabled) {
		for (Button[] row : cells)
			for (Button b : row)
				b.setDisable(!enabled);
	}
}