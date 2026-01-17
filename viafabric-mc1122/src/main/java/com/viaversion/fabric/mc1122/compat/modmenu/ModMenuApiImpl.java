package com.viaversion.fabric.mc1122.compat.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.viaversion.fabric.mc1122.gui.ViaConfigScreen;

public class ModMenuApiImpl implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ViaConfigScreen::new;
	}
}
