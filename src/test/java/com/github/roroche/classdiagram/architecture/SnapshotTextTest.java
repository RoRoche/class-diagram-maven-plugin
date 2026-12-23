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

import java.util.Set;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link SnapshotText}.
 *
 * @since 0.0.6
 */
final class SnapshotTextTest {

    @Test
    void rendersSortedSnapshotLines() {
        MatcherAssert.assertThat(
            "Snapshot text should remain deterministic",
            new SnapshotText(
                new ArchitectureSnapshot(
                    Set.of("z.B", "a.A"),
                    Set.of("i.X"),
                    Set.of("z.B -> a.A"),
                    Set.of("a.A -> z.B")
                )
            ).value(),
            Matchers.is(
                String.format(
                    "%s%n%s%n%s%n%s%n%s%n",
                    "# class-diagram snapshot v1",
                    "class a.A",
                    "class z.B",
                    "interface i.X",
                    "relationship z.B -> a.A"
                ).concat("dependency a.A -> z.B").concat(System.lineSeparator())
            )
        );
    }
}
