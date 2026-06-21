/**
 * Copied from Apache Tika(TM)
 *
 * @license https://github.com/apache/tika/blob/main/LICENSE.txt
 */
package com.cycrilabs.vuestra.utility.files;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import lombok.experimental.UtilityClass;

/**
 * Utility class for working with filenames. For example, this class can be used to normalize filenames.
 */
@UtilityClass
public class FilenameUtils {
    private static final char[] RESERVED_FILENAME_CHARACTERS =
            { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D,
                    0x0E, 0x0F, 0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16, 0x17, 0x18, 0x19, 0x1A,
                    0x1B, 0x1C, 0x1D, 0x1E, 0x1F, '?', ':', '*', '<', '>', '|' };
    private static final Set<Character> RESERVED = new HashSet<>(38);

    static {
        for (final char reservedFilenameCharacter : RESERVED_FILENAME_CHARACTERS) {
            RESERVED.add(Character.valueOf(reservedFilenameCharacter));
        }
    }

    /**
     * Normalizes a filename by replacing all reserved characters with their percent-encoded values.
     *
     * @param name
     *         the filename to normalize
     * @return the normalized filename
     */
    public static String normalize(final String name) {
        if (name == null) {
            throw new IllegalArgumentException("name cannot be null");
        }

        final StringBuilder sb = new StringBuilder();
        for (final char c : name.toCharArray()) {
            if (RESERVED.contains(Character.valueOf(c))) {
                sb.append('%').append((c < 16) ? "0" : "")
                        .append(Integer.toHexString(c).toUpperCase(Locale.ROOT));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
