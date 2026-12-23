package edu.ntu.bto.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

class ConsoleInputTest {
	@Test
	void menuChoiceThatIsNotANumberIsInvalidInsteadOfACrash() {
		assertEquals(-1, ConsoleInput.readMenuChoice(new Scanner("abc\n")));
		assertEquals(3, ConsoleInput.readMenuChoice(new Scanner(" 3 \n")));
	}

	@Test
	void numbersAndDatesAreAskedForAgainUntilValid() {
		assertEquals(5, ConsoleInput.readNonNegativeInt(new Scanner("x\n-1\n5\n"), ""));
		assertEquals(350000.0, ConsoleInput.readPrice(new Scanner("NaN\n-2\n350000\n"), ""));
		assertEquals(LocalDate.of(2026, 1, 31), ConsoleInput.readDate(new Scanner("31/1/2026\n2026-01-31\n"), ""));
	}
}
