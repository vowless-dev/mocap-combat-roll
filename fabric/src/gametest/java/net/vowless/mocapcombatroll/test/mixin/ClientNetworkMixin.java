package net.vowless.mocapcombatroll.test.mixin;

import net.combat_roll.client.ClientNetwork;
import net.combat_roll.network.Packets;
import net.vowless.mocapcombatroll.test.CombatRollTest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientNetwork.class, remap = false)
public class ClientNetworkMixin
{
	@Inject(method = "handleRollAnimation", at = @At("HEAD"))
	private static void atHandleRollPublish(Packets.RollAnimation packet, CallbackInfo ci)
	{
		CombatRollTest.rolling.add(packet.playerId());
	}
}
