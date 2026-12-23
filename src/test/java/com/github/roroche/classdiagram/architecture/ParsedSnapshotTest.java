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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for {@link ParsedSnapshot}.
 *
 * @since 0.0.5
 */
final class ParsedSnapshotTest {

    @Test
    void parsesSnapshotFile(@TempDir final Path temp) throws Exception {
        final Path file = temp.resolve("sample.snapshot.txt");
        Files.writeString(
            file,
            String.format(
                "%s%n%s%n%s%n%s%n%s%n",
                "# class-diagram snapshot v1",
                "class a.A",
                "interface i.X",
                "relationship a.A -> i.X",
                "dependency a.A -> i.X"
            )
        );
        MatcherAssert.assertThat(
            "Parser should rebuild the same snapshot content",
            new ParsedSnapshot(file).value(),
            Matchers.is(
                new ArchitectureSnapshot(
                    Set.of("a.A"),
                    Set.of("i.X"),
                    Set.of("a.A -> i.X"),
                    Set.of("a.A -> i.X")
                )
            )
        );
    }

    @Test
    void rejectsUnsupportedLines(@TempDir final Path temp) throws Exception {
        final Path file = temp.resolve("invalid.snapshot.txt");
        Files.writeString(file, "unknown value");
        MatcherAssert.assertThat(
            "Parser should reject unknown snapshot lines",
            new ParsedSnapshotTest.Failure(new ParsedSnapshot(file)).value(),
            Matchers.hasProperty(
                "message",
                Matchers.is("Unsupported snapshot line: unknown value")
            )
        );
    }

    @Test
    void ignoresBlankLines(@TempDir final Path temp) throws Exception {
        final Path file = temp.resolve("blank-lines.snapshot.txt");
        Files.writeString(
            file,
            String.format("%s%n%n%s%n", "# class-diagram snapshot v1", "class a.A")
        );
        MatcherAssert.assertThat(
            "Blank lines should not affect parsed content",
            new ParsedSnapshot(file).value().classes(),
            Matchers.is(Set.of("a.A"))
        );
    }

    /**
     * Parsing failure.
     *
     * @since 0.0.5
     */
    private static final class Failure {

        /**
         * Parsed snapshot.
         */
        private final ParsedSnapshot parsed;

        private Failure(final ParsedSnapshot parsed) {
            this.parsed = parsed;
        }

        IllegalArgumentException value() {
            IllegalArgumentException failure;
            try {
                this.parsed.value();
                failure = new IllegalArgumentException("No exception");
            } catch (final IllegalArgumentException err) {
                failure = err;
            } catch (final IOException err) {
                failure = new IllegalArgumentException(err.getMessage(), err);
            }
            return failure;
        }
    }
}
