package net.vowless.mocapcombatroll;

import io.netty.buffer.Unpooled;
import net.combat_roll.network.Packets;
import net.combat_roll.network.ServerNetwork;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;

/** Stores the whole animation packet, so it doesn't depend on what exactly Combat Roll puts in it. */
public class RollAction implements MocapAction
{
	private final byte[] data;

	public RollAction(Packets.RollPublish packet, RegistryAccess registryAccess)
	{
		RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
		packet.write(buffer);
		data = new byte[buffer.readableBytes()];
		buffer.readBytes(data);
	}

	public RollAction(Reader reader)
	{
		data = new byte[reader.readPackedInt()];
		for (int i = 0; i < data.length; i++) { data[i] = reader.readByte(); }
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addPackedInt(data.length);
		for (byte b : data) { writer.addByte(b); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor)) { return Result.IGNORED; }

		// ID of the player is replaced with ID of the actor by Combat Roll
		Packets.RollPublish packet = Packets.RollPublish.read(
				new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), ctx.getLevel().registryAccess()));
		ServerNetwork.handleRollPublish(packet, ctx.getLevel().getServer(), actor);
		return Result.OK;
	}
}
