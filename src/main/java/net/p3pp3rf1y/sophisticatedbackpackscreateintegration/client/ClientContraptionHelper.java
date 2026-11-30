package net.p3pp3rf1y.sophisticatedbackpackscreateintegration.client;

import com.zurrtum.create.client.content.contraptions.render.ClientContraption;
import com.zurrtum.create.content.contraptions.Contraption;

/** Client only calls into Create Fly (Contraption#invalidateClientContraptionStructure on Create); keeps the client class away from the server. */
public class ClientContraptionHelper {
	private ClientContraptionHelper() {
	}

	public static void invalidateClientContraptionStructure(Contraption contraption) {
		ClientContraption.invalidateClientContraptionStructure(contraption);
	}
}
