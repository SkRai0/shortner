package cto.shortly.shortner.util;

public final class Base62Encoder {
	private static final char[] ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

	private Base62Encoder() {
	}

	public static String encode(long value) {
		if (value < 0) {
			throw new IllegalArgumentException("Value must be non-negative");
		}
		if (value == 0) {
			return "0";
		}

		StringBuilder sb = new StringBuilder();
		long current = value;
		while (current > 0) {
			int idx = (int) (current % 62);
			sb.append(ALPHABET[idx]);
			current /= 62;
		}
		return sb.reverse().toString();
	}
}
