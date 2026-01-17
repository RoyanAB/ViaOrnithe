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
package com.viaversion.fabric.mc1122.gui;

import com.viaversion.fabric.common.config.AbstractViaConfigScreen;
import com.viaversion.fabric.mc1122.ViaFabric;
import com.viaversion.fabric.common.util.ProtocolUtils;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import java.util.concurrent.CompletableFuture;

@Environment(EnvType.CLIENT)
public class ViaConfigScreen extends GuiScreen implements AbstractViaConfigScreen {
    private static CompletableFuture<Void> latestProtocolSave;
    private final GuiScreen parent;
    private GuiTextField protocolVersion;
    private final ITextComponent title;

    public ViaConfigScreen(GuiScreen parent) {
        super();
        title = new TextComponentTranslation(TITLE_TRANSLATE_ID);
        this.parent = parent;
    }

    @Override
    public void initGui() {
        int entries = 0;

        this.buttonList.add(new ListeneableButton("clientside".hashCode(), calculatePosX(this.width, entries),
                calculatePosY(this.height, entries),
                150,
                20, getClientSideText().getUnformattedText(), this::onClickClientSide));
        entries++;

        this.buttonList.add(new ListeneableButton("hidevia".hashCode(), calculatePosX(this.width, entries),
                calculatePosY(this.height, entries),
                150,
                20, getHideViaButtonText().getUnformattedText(), this::onHideViaButton));
        entries++;

        protocolVersion = new GuiTextField("protover".hashCode(), fontRenderer,
                calculatePosX(this.width, entries),
                calculatePosY(this.height, entries),
                150,
                20);
        protocolVersion.setText(new TextComponentTranslation(VERSION_TRANSLATE_ID).getUnformattedText());
        entries++;

        protocolVersion.setValidator(ProtocolUtils::isStartOfProtocolText);
        protocolVersion.setGuiResponder(new ChangedListener(this::onChangeVersionField));
        int clientSideVersion = ViaFabric.config.getClientSideVersion();
        protocolVersion.setText(ProtocolUtils.getProtocolName(clientSideVersion));
        onChangeVersionField(protocolVersion.getText());

        //this.children.add(protocolVersion);

        buttonList.add(new ListeneableButton("done".hashCode(), this.width / 2 - 100, this.height - 40, 200, 20, new TextComponentTranslation("gui.done").getUnformattedText(),
                (buttonWidget) -> Minecraft.getMinecraft().displayGuiScreen(this.parent)));
    }

    private void onChangeVersionField(String text) {
        //protocolVersion.setSuggestion(null);
        int newVersion = ViaFabric.config.getClientSideVersion();

        Integer parsed = ProtocolUtils.parseProtocolId(text);
        boolean validProtocol;

        if (parsed != null) {
            newVersion = parsed;
            validProtocol = true;
        } else {
            validProtocol = false;
        }

        protocolVersion.setTextColor(getProtocolTextColor(ProtocolVersion.getProtocol(newVersion), validProtocol));

        int finalNewVersion = newVersion;
        if (latestProtocolSave == null) latestProtocolSave = CompletableFuture.completedFuture(null);
        ViaFabric.config.setClientSideVersion(finalNewVersion);
        latestProtocolSave = latestProtocolSave.thenRunAsync(ViaFabric.config::save, ViaFabric.ASYNC_EXECUTOR);
    }

    private void onClickClientSide(GuiButton widget) {
        if (!ViaFabric.config.isClientSideEnabled()) {
            Minecraft.getMinecraft().displayGuiScreen(new GuiYesNo(
                    (answer, id) -> {
                        if (answer) {
                            ViaFabric.config.setClientSideEnabled(true);
                            ViaFabric.config.save();
                            widget.displayString = getClientSideText().getUnformattedText();
                        }
                        Minecraft.getMinecraft().displayGuiScreen(this);
                    },
                    new TextComponentTranslation("gui.enable_client_side.question").getUnformattedText(),
                    new TextComponentTranslation("gui.enable_client_side.warning").getUnformattedText(),
                    new TextComponentTranslation("gui.enable_client_side.enable").getUnformattedText(),
                    new TextComponentTranslation("gui.cancel").getUnformattedText(),
                    "via anticheat consent".hashCode()
            ));
        } else {
            ViaFabric.config.setClientSideEnabled(false);
            ViaFabric.config.save();
        }
        widget.displayString = getClientSideText().getUnformattedText();
    }

    @Override
    public void onGuiClosed() {
        ViaFabric.config.save();
    }

    private TextComponentTranslation getClientSideText() {
        return ViaFabric.config.isClientSideEnabled() ?
                new TextComponentTranslation("gui.client_side.disable")
                : new TextComponentTranslation("gui.client_side.enable");
    }

    private TextComponentTranslation getHideViaButtonText() {
        return ViaFabric.config.isHideButton() ?
                new TextComponentTranslation("gui.hide_via_button.disable") : new TextComponentTranslation("gui.hide_via_button.enable");
    }

    private void onHideViaButton(GuiButton widget) {
        ViaFabric.config.setHideButton(!ViaFabric.config.isHideButton());
        ViaFabric.config.save();
        widget.displayString = getHideViaButtonText().getUnformattedText();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float delta) {
        this.drawDefaultBackground();
        drawCenteredString(this.fontRenderer, this.title.getUnformattedText(), this.width / 2, 20, 16777215);
        super.drawScreen(mouseX, mouseY, delta);
        protocolVersion.drawTextBox();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        protocolVersion.updateCursorCounter();
    }

    @Override
    protected void keyTyped(char character, int code) {
        super.keyTyped(character, code);
        protocolVersion.textboxKeyTyped(character, code);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        protocolVersion.mouseClicked(mouseX, mouseY, button);
    }
}

