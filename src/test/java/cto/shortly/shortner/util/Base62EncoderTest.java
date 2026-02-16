package cto.shortly.shortner.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class Base62EncoderTest {

	@Test
	void encodeKnownValues() {
		assertEquals("0", Base62Encoder.encode(0));
		assertEquals("1", Base62Encoder.encode(1));
		assertEquals("z", Base62Encoder.encode(35));
		assertEquals("Z", Base62Encoder.encode(61));
		assertEquals("10", Base62Encoder.encode(62));
		assertEquals("21", Base62Encoder.encode(125));
	}

	@Test
	void rejectNegativeValues() {
		assertThrows(IllegalArgumentException.class, () -> Base62Encoder.encode(-1));
	}
}
