/*
 * This file is part of ViaFabric - https://github.com/ViaVersion/ViaFabric
 * Copyright (C) 2018-2026 ViaVersion and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.viaversion.fabric.mc1122.mixin.gui.client;

import com.viaversion.fabric.mc1122.ViaFabric;
import com.viaversion.fabric.mc1122.gui.ViaButton;
import com.viaversion.fabric.mc1122.gui.ViaConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiMultiplayer.class)
public abstract class MixinMultiplayerScreen extends GuiScreen {
    protected MixinMultiplayerScreen(UnsupportedOperationException e) {
        super();
        throw e;
    }

    @Inject(method = "initGui", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        GuiButton enableClientSideViaVersion = new ViaButton("via".hashCode(), this.width / 2 + 113, 10,
                40, 20, // Size
                0, 0, // Start pos of texture
                20, // v Hover offset
                new ResourceLocation("viafabric:textures/gui/widgets.png"),
                256, 256, // Texture size
                it -> Minecraft.getMinecraft().displayGuiScreen(new ViaConfigScreen(this)),
                new TextComponentTranslation("gui.via_button").getUnformattedText());
        if (ViaFabric.config.isHideButton()) enableClientSideViaVersion.visible = false;
        this.buttonList.add(enableClientSideViaVersion);
    }
}
