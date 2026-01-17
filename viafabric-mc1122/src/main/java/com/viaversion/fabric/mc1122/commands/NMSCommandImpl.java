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
package com.viaversion.fabric.mc1122.commands;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import com.viaversion.viaversion.api.command.ViaVersionCommand;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public class NMSCommandImpl extends CommandBase {
    private final ViaVersionCommand handler;

    public NMSCommandImpl(ViaVersionCommand handler) {
        this.handler = handler;
    }

    @Override
    public String getName() {
        return "viaversion";
    }

    @Override
    public List<String> getAliases() {
        return Arrays.asList("vvfabric", "viaver");
    }

    @Override
    public void execute(MinecraftServer minecraftServer, ICommandSender commandSource, String[] strings) {
        handler.onCommand(new NMSCommandSender(commandSource), strings);
    }

    @Override
    public String getUsage(ICommandSender commandSource) {
        return "/viaversion [help|subcommand]";
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender commandSource, String[] strings, @Nullable BlockPos pos) {
        return handler.onTabComplete(new NMSCommandSender(commandSource), strings);
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }
}
