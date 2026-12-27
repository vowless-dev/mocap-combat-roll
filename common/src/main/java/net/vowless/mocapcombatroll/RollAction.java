package net.vowless.mocapcombatroll;

import io.netty.buffer.Unpooled;
import net.combatroll.network.ServerNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

/** Stores the whole animation packet, so it doesn't depend on what exactly Combat Roll puts in it. */
public class RollAction implements MocapAction
{
	private static final String RECEIVER = "lambda$initializeHandlers$5";
	private static @Nullable Method receiver = null;
	private final byte[] data;

	public RollAction(byte[] data)
	{
		this.data = data;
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

		try
		{
			// ID of the player is replaced with ID of the actor by it
			if (receiver == null) { receiver = findReceiver(); }
			receiver.invoke(null, ctx.getLevel().getServer(), actor, actor.connection, new FriendlyByteBuf(Unpooled.wrappedBuffer(data)), null);
			return Result.OK;
		}
		catch (ReflectiveOperationException e)
		{
			MocapCombatRoll.LOGGER.warn("Failed to play roll", e);
			return Result.ERROR;
		}
	}

	private static Method findReceiver() throws NoSuchMethodException
	{
		for (Method method : ServerNetwork.class.getDeclaredMethods())
		{
			if (!method.getName().equals(RECEIVER)) { continue; }
			method.setAccessible(true);
			return method;
		}
		throw new NoSuchMethodException(RECEIVER);
	}
}
