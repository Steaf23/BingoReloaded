package io.github.steaf23.bingoreloadedcompanion.network;

import io.github.steaf23.bingoreloaded.protocol.data.ServerSettings;
import io.github.steaf23.bingoreloaded.protocol.payload.BingoReloadedPayloads;
import io.github.steaf23.bingoreloadedcompanion.BingoReloadedCompanion;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ServerAckPayload(ServerSettings settings) implements CustomPacketPayload {

	public static final CustomPacketPayload.Type<ServerAckPayload> ID = new CustomPacketPayload.Type<>(
			Identifier.fromNamespaceAndPath(BingoReloadedCompanion.ADDON_ID, BingoReloadedPayloads.SERVER_ACK.key().value())
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, ServerAckPayload> CODEC = StreamCodecs.create(
			BingoReloadedPayloads.SERVER_ACK, ServerAckPayload::settings,
			ServerAckPayload::new);


	@Override
	public Type<? extends ServerAckPayload> type() {
		return ID;
	}
}
