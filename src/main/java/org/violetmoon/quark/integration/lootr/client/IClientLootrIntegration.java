package org.violetmoon.quark.integration.lootr.client;

import org.violetmoon.zeta.client.event.load.ZClientSetup;
import org.violetmoon.zeta.client.event.load.ZRegisterClientExtension;

public interface IClientLootrIntegration {

	default void clientSetup(ZClientSetup event) {

	}

	default void setItemExtensions(ZRegisterClientExtension event) {

	}

	class Dummy implements IClientLootrIntegration {
	}

}
