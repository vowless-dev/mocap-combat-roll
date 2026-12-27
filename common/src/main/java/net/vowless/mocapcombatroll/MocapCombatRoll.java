package net.vowless.mocapcombatroll;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records rolls of Combat Roll and plays them for actors. */
public class MocapCombatRoll
{
	public static final String MOD_ID = "mocap_combat_roll";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static @Nullable MocapExtension extension = null;

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerAction(0, (reader, data) -> new RollAction(reader)); }
		});
	}

	/** Called on the network thread, for every roll of a real player. */
	public static void onRollPublish(FriendlyByteBuf buffer, ServerPlayer player)
	{
		if (extension == null || !extension.isRecordingActive()) { return; }
		byte[] data = new byte[buffer.readableBytes()];
		buffer.getBytes(buffer.readerIndex(), data); // doesn't move the reader
		player.level().getServer().execute(() -> extension.findRecordingByRecordedPlayer(player)
				.forEach((recording) -> recording.addAction(new RollAction(data))));
	}
}
