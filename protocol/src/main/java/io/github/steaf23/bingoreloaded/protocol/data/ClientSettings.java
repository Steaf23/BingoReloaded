package io.github.steaf23.bingoreloaded.protocol.data;

import io.github.steaf23.bingoreloaded.protocol.codec.ByteCodec;

import java.io.EOFException;

public record ClientSettings(boolean useClientCreator, int dataVersion) {

	public static final ByteCodec<ClientSettings> CODEC = ByteCodec.create(
			(buf, context) -> {
				ByteCodec.BOOL.encode(buf, context.useClientCreator);
				ByteCodec.INT.encode(buf, context.dataVersion);
			}, (buf) -> {
				boolean useClientCreator = ByteCodec.BOOL.decode(buf);
				int version;
				try {
					version = ByteCodec.INT.decode(buf);
				} catch (EOFException e) {
					version = 0;
				}
				return new ClientSettings(
						useClientCreator,
						version);
			});
}
