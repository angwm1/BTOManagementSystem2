package edu.ntu.bto.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Reads validated values from the console. Each method asks again until the
 * input is usable, so a typing mistake never ends the program.
 */
public final class ConsoleInput {

	private ConsoleInput() {
	}

	/**
	 * Reads a menu choice.
	 * 
	 * @param scanner The console scanner.
	 * @return The number entered, or -1 (never a valid option) if the input is not
	 *         a whole number.
	 */
	public static int readMenuChoice(Scanner scanner) {
		try {
			return Integer.parseInt(scanner.nextLine().trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/**
	 * Reads a whole number that is zero or more.
	 * 
	 * @param scanner The console scanner.
	 * @param prompt  The text shown before each attempt.
	 * @return The number entered.
	 */
	public static int readNonNegativeInt(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			int value = readMenuChoice(scanner);
			if (value >= 0) {
				return value;
			}
			System.out.println("Invalid number entered. Try again.");
		}
	}

	/**
	 * Reads a price that is zero or more.
	 * 
	 * @param scanner The console scanner.
	 * @param prompt  The text shown before each attempt.
	 * @return The price entered.
	 */
	public static double readPrice(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			try {
				double value = Double.parseDouble(scanner.nextLine().trim());
				if (value >= 0 && Double.isFinite(value)) {
					return value;
				}
			} catch (NumberFormatException e) {
				// Fall through and ask again.
			}
			System.out.println("Invalid number entered. Try again.");
		}
	}

	/**
	 * Reads a date in yyyy-MM-dd format.
	 * 
	 * @param scanner The console scanner.
	 * @param prompt  The text shown before each attempt.
	 * @return The date entered.
	 */
	public static LocalDate readDate(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			try {
				return LocalDate.parse(scanner.nextLine().trim());
			} catch (DateTimeParseException e) {
				System.out.println("Invalid date entered. Use yyyy-MM-dd.");
			}
		}
	}
}
