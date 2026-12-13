package il.cshaifasweng.OCSFMediatorExample.client;

import org.greenrobot.eventbus.EventBus;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import il.cshaifasweng.OCSFMediatorExample.entities.GameStart;
import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;

/**
 * The networking side of the client. It receives objects from the server and,
 * acting as a Publisher, posts them on the EventBus. The GUI controller is a
 * Subscriber that reacts to them, so these two classes never call each other
 * directly (the EventBus is the mediator).
 */
public class SimpleClient extends AbstractClient {

	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}

	@Override
	protected void handleMessageFromServer(Object msg) {
		if (msg instanceof GameStart) {
			EventBus.getDefault().post((GameStart) msg);
		} else if (msg instanceof GameUpdate) {
			EventBus.getDefault().post((GameUpdate) msg);
		} else if (msg instanceof GameMessage) {
			EventBus.getDefault().post((GameMessage) msg);
		} else {
			System.out.println(msg);
		}
	}

	/** Create (once) the client that connects to the given server. */
	public static SimpleClient getClient(String host, int port) {
		if (client == null) {
			client = new SimpleClient(host, port);
		}
		return client;
	}

	/** Get the already-created client (or null if Connect wasn't pressed yet). */
	public static SimpleClient getClient() {
		return client;
	}
}