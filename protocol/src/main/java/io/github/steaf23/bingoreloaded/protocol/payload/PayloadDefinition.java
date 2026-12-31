package io.github.steaf23.bingoreloaded.protocol.payload;

import io.github.steaf23.bingoreloaded.protocol.codec.ByteCodec;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.Keyed;

import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public record PayloadDefinition<T>(Key key, NavigableMap<Integer, ByteCodec<T>> codecs) implements Keyed {

	public PayloadDefinition(String id, ByteCodec<T> codec) {
		this(Key.key("bingoreloaded", id), new TreeMap<>(Map.of(0, codec)));
	}

	public ByteCodec<T> codec(int version) {
		Map.Entry<Integer, ByteCodec<T>> entry = codecs.floorEntry(version);

		if (entry == null) {
			throw new IllegalArgumentException("Unsupported bingo protocol version: " + version);
		}

		return entry.getValue();
	}

	public static <T> Builder<T> builder(Key key) {
		return new Builder<>(key);
	}

	public static <T> Builder<T> builder(String key) {
		return new Builder<>(Key.key("bingoreloaded", key));
	}

	public static class Builder<T> {

		private final Key key;
		private final NavigableMap<Integer, ByteCodec<T>> codecs = new TreeMap<>();

		private Builder(Key key) {
			this.key = key;
		}

		public Builder<T> codec(int version, ByteCodec<T> codec) {
			codecs.put(version, codec);
			return this;
		}

		public PayloadDefinition<T> build() {
			if (codecs.isEmpty()) {
				throw new IllegalStateException("At least one codec must be registered");
			}

			return new PayloadDefinition<>(key, new TreeMap<>(codecs));
		}
	}
}
