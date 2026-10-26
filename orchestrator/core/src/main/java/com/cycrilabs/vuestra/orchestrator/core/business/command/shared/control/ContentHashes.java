package com.cycrilabs.vuestra.orchestrator.core.business.command.shared.control;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;

/**
 * Computes hashes of file contents to find files with the same content.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ContentHashes {
    /**
     * @return the SHA-256 hash of the content as lower-case hex string
     */
    public static String sha256(final InputStream content) throws IOException {
        final MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (final NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        try (DigestInputStream stream = new DigestInputStream(content, digest)) {
            stream.transferTo(OutputStream.nullOutputStream());
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    /**
     * @return the SHA-256 hash of the uploaded file as lower-case hex string
     */
    public static String sha256(final UploadedFile file) {
        try (InputStream content = file.open()) {
            return sha256(content);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
