package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/** A move a player wants to make: the cell (row, col) on the 3x3 board.
 *  The symbol is filled in by the server (it knows whose turn it is). */
public class Move implements Serializable {
	private static final long serialVersionUID = 1L;

	private int row;
	private int col;
	private String symbol; // "X" or "O" (optional when the client sends it)

	public Move(int row, int col) {
		this.row = row;
		this.col = col;
	}

	public Move(int row, int col, String symbol) {
		this.row = row;
		this.col = col;
		this.symbol = symbol;
	}

	public int getRow()        { return row; }
	public int getCol()        { return col; }
	public String getSymbol()  { return symbol; }
	public void setSymbol(String symbol) { this.symbol = symbol; }
}
