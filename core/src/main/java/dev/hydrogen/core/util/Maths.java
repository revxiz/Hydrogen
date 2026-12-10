package dev.hydrogen.core.util;

/** Shared numeric utilities safe against NaN and infinity. */
public final class Maths {
	private Maths() {
	}

	/** Clamps {@code value} into {@code [min, max]}; non-finite inputs return {@code min}. */
	public static double clamp(double value, double min, double max) {
		if (!Double.isFinite(value) || value < min) {
			return min;
		}

		return Math.min(value, max);
	}

	/** Clamps {@code value} into {@code [min, max]}; non-finite inputs return {@code min}. */
	public static float clamp(float value, float min, float max) {
		if (!Float.isFinite(value) || value < min) {
			return min;
		}

		return Math.min(value, max);
	}

	/** Clamps {@code value} into {@code [min, max]}. */
	public static int clamp(int value, int min, int max) {
		return value < min ? min : Math.min(value, max);
	}
}
