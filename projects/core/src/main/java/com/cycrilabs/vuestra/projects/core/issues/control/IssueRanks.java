package com.cycrilabs.vuestra.projects.core.issues.control;

import java.text.MessageFormat;

/**
 * Lexicographic ranks of issues: the order of issues is the order of their ranks as strings, so
 * an issue is moved by giving it a rank between the ranks of its new neighbors, without changing
 * the ranks of other issues.
 * <p>
 * A rank consists of an integer part and an optional fraction, using the digits {@code 0-9},
 * {@code A-Z} and {@code a-z} (in byte order). The head of the integer part tells its length:
 * {@code a} to {@code z} are followed by 1 to 26 digits, {@code Z} to {@code A} by 1 to 26 digits
 * for "negative" integers. Appending or prepending an issue increments or decrements the integer
 * part, so ranks stay short; ranks between two others get a fraction, which never ends with
 * {@code 0}. This follows the "fractional indexing" scheme of David Greenspan.
 * <p>
 * Ranks must be compared by bytes ({@link String#compareTo}, {@code COLLATE "C"} in the
 * database), not by a locale.
 */
public final class IssueRanks {
    static final String DIGITS =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final char ZERO = DIGITS.charAt(0);
    private static final char LAST = DIGITS.charAt(DIGITS.length() - 1);
    private static final String SMALLEST_INTEGER = "A" + String.valueOf(ZERO).repeat(26);

    private IssueRanks() {
    }

    /**
     * Returns a rank between the given ranks.
     *
     * @param before the rank to be after, {@code null} for the start
     * @param after  the rank to be before, {@code null} for the end
     * @return a rank greater than {@code before} and less than {@code after}
     * @throws IllegalArgumentException if a rank is invalid or {@code before} is not less than
     *                                  {@code after}
     */
    public static String between(final String before, final String after) {
        if (before != null) {
            validate(before);
        }
        if (after != null) {
            validate(after);
        }
        if (before != null && after != null && before.compareTo(after) >= 0) {
            throw new IllegalArgumentException(
                    MessageFormat.format("Rank {0} is not less than {1}.", before, after));
        }

        if (before == null) {
            return after == null ? "a" + ZERO : rankBefore(after);
        }
        if (after == null) {
            return rankAfter(before);
        }

        final String integerBefore = integerPart(before);
        final String integerAfter = integerPart(after);
        final String fractionBefore = before.substring(integerBefore.length());
        if (integerBefore.equals(integerAfter)) {
            return integerBefore + midpoint(fractionBefore,
                    after.substring(integerAfter.length()));
        }
        final String incremented = increment(integerBefore);
        if (incremented != null && incremented.compareTo(after) < 0) {
            return incremented;
        }
        return integerBefore + midpoint(fractionBefore, null);
    }

    /**
     * Checks whether the given string is a valid rank.
     *
     * @param rank the rank to check
     * @return {@code true} if the rank is valid
     */
    public static boolean isValid(final String rank) {
        try {
            validate(rank);
            return true;
        } catch (final IllegalArgumentException e) {
            return false;
        }
    }

    private static String rankBefore(final String after) {
        final String integerAfter = integerPart(after);
        if (integerAfter.equals(SMALLEST_INTEGER)) {
            return integerAfter + midpoint("", after.substring(integerAfter.length()));
        }
        if (integerAfter.compareTo(after) < 0) {
            // after has a fraction, its integer part alone is less
            return integerAfter;
        }
        final String decremented = decrement(integerAfter);
        if (decremented == null) {
            throw new IllegalArgumentException("Cannot rank before " + after + ".");
        }
        return decremented;
    }

    private static String rankAfter(final String before) {
        final String integerBefore = integerPart(before);
        final String incremented = increment(integerBefore);
        return incremented != null
               ? incremented
               : integerBefore + midpoint(before.substring(integerBefore.length()), null);
    }

    /**
     * Returns a fraction between the given fractions, {@code null} as upper bound for the end.
     * The fractions must not end with {@code 0}.
     */
    private static String midpoint(final String lower, final String upper) {
        if (upper != null) {
            int n = 0;
            while (n < upper.length() && digitOrZero(lower, n) == upper.charAt(n)) {
                n++;
            }
            if (n > 0) {
                return upper.substring(0, n) + midpoint(
                        lower.substring(Math.min(n, lower.length())), upper.substring(n));
            }
        }
        final int digitLower = lower.isEmpty() ? 0 : DIGITS.indexOf(lower.charAt(0));
        final int digitUpper = upper != null ? DIGITS.indexOf(upper.charAt(0)) : DIGITS.length();
        if (digitUpper - digitLower > 1) {
            return String.valueOf(DIGITS.charAt((digitLower + digitUpper + 1) / 2));
        }
        if (upper != null && upper.length() > 1) {
            return upper.substring(0, 1);
        }
        return DIGITS.charAt(digitLower) + midpoint(lower.isEmpty() ? "" : lower.substring(1),
                null);
    }

    private static char digitOrZero(final String value, final int index) {
        return index < value.length() ? value.charAt(index) : ZERO;
    }

    private static int integerLength(final char head) {
        if (head >= 'a' && head <= 'z') {
            return head - 'a' + 2;
        }
        if (head >= 'A' && head <= 'Z') {
            return 'Z' - head + 2;
        }
        throw new IllegalArgumentException("Invalid rank head: " + head);
    }

    private static String integerPart(final String rank) {
        final int length = integerLength(rank.charAt(0));
        if (length > rank.length()) {
            throw new IllegalArgumentException("Invalid rank: " + rank);
        }
        return rank.substring(0, length);
    }

    private static void validate(final String rank) {
        if (rank.isEmpty() || rank.equals(SMALLEST_INTEGER)) {
            throw new IllegalArgumentException("Invalid rank: " + rank);
        }
        for (int i = 0; i < rank.length(); i++) {
            if (DIGITS.indexOf(rank.charAt(i)) < 0) {
                throw new IllegalArgumentException("Invalid rank: " + rank);
            }
        }
        final String integer = integerPart(rank);
        if (rank.length() > integer.length() && rank.charAt(rank.length() - 1) == ZERO) {
            throw new IllegalArgumentException("Invalid rank: " + rank);
        }
    }

    /**
     * Increments an integer part, {@code null} if it is the largest one.
     */
    private static String increment(final String integer) {
        final char head = integer.charAt(0);
        final char[] digits = integer.substring(1).toCharArray();
        boolean carry = true;
        for (int i = digits.length - 1; carry && i >= 0; i--) {
            final int digit = DIGITS.indexOf(digits[i]) + 1;
            if (digit == DIGITS.length()) {
                digits[i] = ZERO;
            } else {
                digits[i] = DIGITS.charAt(digit);
                carry = false;
            }
        }
        if (!carry) {
            return head + new String(digits);
        }
        if (head == 'Z') {
            return "a" + ZERO;
        }
        if (head == 'z') {
            return null;
        }
        final char nextHead = (char) (head + 1);
        final String rest = new String(digits);
        // the integers grow by one digit from a on and shrink by one digit up to Z
        return nextHead > 'a'
               ? nextHead + rest + ZERO
               : nextHead + rest.substring(0, rest.length() - 1);
    }

    /**
     * Decrements an integer part, {@code null} if it is the smallest one.
     */
    private static String decrement(final String integer) {
        final char head = integer.charAt(0);
        final char[] digits = integer.substring(1).toCharArray();
        boolean borrow = true;
        for (int i = digits.length - 1; borrow && i >= 0; i--) {
            final int digit = DIGITS.indexOf(digits[i]) - 1;
            if (digit == -1) {
                digits[i] = LAST;
            } else {
                digits[i] = DIGITS.charAt(digit);
                borrow = false;
            }
        }
        if (!borrow) {
            return head + new String(digits);
        }
        if (head == 'a') {
            return "Z" + LAST;
        }
        if (head == 'A') {
            return null;
        }
        final char previousHead = (char) (head - 1);
        final String rest = new String(digits);
        return previousHead < 'Z'
               ? previousHead + rest + LAST
               : previousHead + rest.substring(0, rest.length() - 1);
    }
}
