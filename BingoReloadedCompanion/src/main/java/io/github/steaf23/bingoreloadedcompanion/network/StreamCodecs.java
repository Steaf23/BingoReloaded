package io.github.steaf23.bingoreloadedcompanion.network;

import io.github.steaf23.bingoreloaded.protocol.codec.ByteCodec;
import io.github.steaf23.bingoreloaded.protocol.payload.PayloadDefinition;
import io.github.steaf23.bingoreloadedcompanion.BingoReloadedCompanion;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.io.IOException;
import java.util.function.Function;

public class StreamCodecs {

	public static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromByteCodec(ByteCodec<T> codec) {
		return StreamCodec.of((buf, value) -> {
			try {
				codec.encode(new ByteBufOutputStream(buf), value);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}, (buf) -> {
			try {
				return codec.decode(new ByteBufInputStream(buf));
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		});
	}

	public static <T, P extends CustomPacketPayload> StreamCodec<RegistryFriendlyByteBuf, P> create(
			PayloadDefinition<T> definition,
			Function<P, T> getter,
			Function<T, P> constructor
	) {
		return StreamCodec.of(
				(buf, payload) -> {
					StreamCodecs.fromByteCodec(
							definition.codec(BingoReloadedCompanion.serverVersion())
					).encode(buf, getter.apply(payload));
				},
				buf -> constructor.apply(
						StreamCodecs.fromByteCodec(
								definition.codec(BingoReloadedCompanion.serverVersion())
						).decode(buf)
				)
		);
	}
}
