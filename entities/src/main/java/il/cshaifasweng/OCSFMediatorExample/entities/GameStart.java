package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/** Sent by the server to each player when a game begins:
 *  which symbol they are, and whether they move first. */
public class GameStart implements Serializable {
	private static final long serialVersionUID = 1L;

	private String symbol;   // "X" or "O"
	private boolean yourTurn;

	public GameStart(String symbol, boolean yourTurn) {
		this.symbol = symbol;
		this.yourTurn = yourTurn;
	}

	public String getSymbol()  { return symbol; }
	public boolean isYourTurn() { return yourTurn; }
}
