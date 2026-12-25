package net.vowless.mocapcombatroll.mixin;

import net.combat_roll.network.Packets;
import net.combat_roll.network.ServerNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.vowless.mocapcombatroll.MocapCombatRoll;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerNetwork.class, remap = false)
public class ServerNetworkMixin
{
	@Inject(method = "handleRollPublish", at = @At("HEAD"))
	private static void atHandleRollPublish(Packets.RollPublish packet, MinecraftServer server, ServerPlayer player, CallbackInfo ci)
	{
		MocapCombatRoll.onRollPublish(packet, player);
	}
}
