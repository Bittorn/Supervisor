package com.windtempos.mixin;

import com.mojang.authlib.GameProfile;
import com.windtempos.SupervisorCommon;
import com.windtempos.censor.CensorHandler;
import com.windtempos.seen.SeenHandler;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerGamePacketListenerImpl.class, priority = Integer.MAX_VALUE - 1000)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Shadow
    protected abstract GameProfile playerProfile();

    @Inject(method = "handleChat", cancellable = true, at = @At("HEAD"))
    private void handleChat(ServerboundChatPacket packet, CallbackInfo ci) {
        CensorHandler.processMessage(packet, ci, player);
    }

    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerCommonPacketListenerImpl;onDisconnect(Lnet/minecraft/network/DisconnectionDetails;)V"), method = "onDisconnect")
    private void onPlayerLeave(DisconnectionDetails details, CallbackInfo ci) {
        SeenHandler.setPlayerLastSeen(playerProfile());
    }

}
