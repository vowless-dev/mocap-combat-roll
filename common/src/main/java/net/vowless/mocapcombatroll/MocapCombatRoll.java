package net.vowless.mocapcombatroll;

import net.combat_roll.network.Packets;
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
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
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

	/** Called on the network or the server thread, for every attack of a real player. */
	public static void onRollPublish(Packets.RollPublish packet, ServerPlayer player)
	{
		if (extension == null || !extension.isRecordingActive()) { return; }
		player.level().getServer().execute(() -> extension.findRecordingByRecordedPlayer(player)
				.forEach((recording) -> recording.addAction(new RollAction(packet, player.registryAccess()))));
	}
}
