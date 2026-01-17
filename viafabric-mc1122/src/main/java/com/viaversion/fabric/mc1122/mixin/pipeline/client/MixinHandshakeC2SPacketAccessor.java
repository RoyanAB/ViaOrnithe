package com.viaversion.fabric.mc1122.mixin.pipeline.client;

import net.minecraft.network.handshake.client.C00Handshake;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(C00Handshake.class)
public interface MixinHandshakeC2SPacketAccessor {
    @Accessor
    void setProtocolVersion(int version);
}
