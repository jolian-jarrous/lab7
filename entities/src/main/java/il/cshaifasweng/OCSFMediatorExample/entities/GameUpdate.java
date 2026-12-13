package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/** Sent by the server to each player after every move.
 *  Tells them which cell was just filled and with what symbol,
 *  whether it is now their turn, and the game result from their point of view. */
public class GameUpdate implements Serializable {
	private static final long serialVersionUID = 1L;

	private int row;
	private int col;
	private String symbol;   // the symbol that was just placed
	private boolean yourTurn; // is it the receiver's turn now?
	private String result;    // "NONE", "WIN", "LOSE", or "DRAW"

	public GameUpdate(int row, int col, String symbol, boolean yourTurn, String result) {
		this.row = row;
		this.col = col;
		this.symbol = symbol;
		this.yourTurn = yourTurn;
		this.result = result;
	}

	public int getRow()        { return row; }
	public int getCol()        { return col; }
	public String getSymbol()  { return symbol; }
	public boolean isYourTurn() { return yourTurn; }
	public String getResult()  { return result; }
}
