/*
 * MIT License
 *
 * Copyright (c) 2026 Romain Rochegude
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package com.github.roroche.classdiagram.architecture;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import org.cactoos.Scalar;

/**
 * Parsed architecture snapshot.
 *
 * @since 0.0.5
 */
public final class ParsedSnapshot implements Scalar<ArchitectureSnapshot> {

    /**
     * Snapshot file.
     */
    private final Path file;

    /**
     * New parsed snapshot.
     *
     * @param file Snapshot file
     */
    public ParsedSnapshot(final Path file) {
        this.file = file;
    }

    @Override
    public ArchitectureSnapshot value() throws IOException {
        final Set<String> classes = new TreeSet<>();
        final Set<String> interfaces = new TreeSet<>();
        final Set<String> rels = new TreeSet<>();
        final Set<String> dependencies = new TreeSet<>();
        for (final String raw : Files.readAllLines(
            this.file,
            StandardCharsets.UTF_8
        )) {
            final String line = raw.trim();
            if (!line.isEmpty() && !line.startsWith("#")) {
                if (line.startsWith("class ")) {
                    classes.add(line.substring("class ".length()).trim());
                } else if (line.startsWith("interface ")) {
                    interfaces.add(line.substring("interface ".length()).trim());
                } else if (line.startsWith("relationship ")) {
                    rels.add(
                        line.substring("relationship ".length()).trim()
                    );
                } else if (line.startsWith("dependency ")) {
                    dependencies.add(line.substring("dependency ".length()).trim());
                } else {
                    throw new IllegalArgumentException(
                        String.format("Unsupported snapshot line: %s", line)
                    );
                }
            }
        }
        return new ArchitectureSnapshot(
            classes,
            interfaces,
            rels,
            dependencies
        );
    }
}
