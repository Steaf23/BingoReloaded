package io.github.steaf23.bingoreloaded.protocol.data;

import io.github.steaf23.bingoreloaded.protocol.codec.ByteCodec;

import java.io.EOFException;

public record ServerSettings(int dataVersion) {
	public static final ByteCodec<ServerSettings> CODEC = ByteCodec.create(
			(buf, context) -> {
				ByteCodec.INT.encode(buf, context.dataVersion);
			}, (buf) -> {
				int version;
				try {
					version = ByteCodec.INT.decode(buf);
				} catch (EOFException e) {
					version = 0;
				}
				return new ServerSettings(
						version);
			});
}
