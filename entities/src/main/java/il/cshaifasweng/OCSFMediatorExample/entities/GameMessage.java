package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/** A plain text notice from the server (waiting for a player, game full,
 *  opponent disconnected, ...). resetBoard tells the client to clear the board. */
public class GameMessage implements Serializable {
	private static final long serialVersionUID = 1L;

	private String text;
	private boolean resetBoard;

	public GameMessage(String text, boolean resetBoard) {
		this.text = text;
		this.resetBoard = resetBoard;
	}

	public String getText()        { return text; }
	public boolean isResetBoard()  { return resetBoard; }
}
