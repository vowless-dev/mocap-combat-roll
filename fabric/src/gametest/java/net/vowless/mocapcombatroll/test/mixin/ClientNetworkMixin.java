package net.vowless.mocapcombatroll.test.mixin;

import net.combatroll.client.ClientNetwork;
import net.combatroll.network.Packets;
import net.vowless.mocapcombatroll.test.CombatRollTest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientNetwork.class, remap = false)
public class ClientNetworkMixin
{
	@Inject(method = "lambda$initializeHandlers$0", at = @At("HEAD"))
	private static void atHandleRollPublish(net.minecraft.client.Minecraft minecraft, Packets.RollAnimation packet, CallbackInfo ci)
	{
		CombatRollTest.rolling.add(packet.playerId());
	}
}
