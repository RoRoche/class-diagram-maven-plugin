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
 * Tests for {@link ArchitectureDiffText}.
 *
 * @since 0.0.6
 */
final class ArchitectureDiffTextTest {

    @Test
    void reportsAddedAndRemovedChanges() {
        MatcherAssert.assertThat(
            "Diff should summarize added and removed architecture elements",
            new ArchitectureDiffText(
                new ArchitectureSnapshot(
                    Set.of("a.A"),
                    Set.of("i.X"),
                    Set.of("a.A -> i.X"),
                    Set.of("a.A -> i.X")
                ),
                new ArchitectureSnapshot(
                    Set.of("a.A", "b.B"),
                    Set.of("i.Y"),
                    Set.of("b.B -> i.Y", "a.A -> i.Y"),
                    Set.of("b.B -> a.A")
                )
            ).value(),
            Matchers.is(
                String.format(
                    "%s%n%s%n%s%n%s%n%s%n%s%n%s%n",
                    "+ 1 class added",
                    "+ 1 interface added",
                    "+ 2 relationships added",
                    "+ 1 direct dependency added",
                    "- 1 interface removed",
                    "- 1 relationship removed",
                    "- 1 direct dependency removed"
                )
            )
        );
    }

    @Test
    void reportsNoChange() {
        final ArchitectureSnapshot snapshot = new ArchitectureSnapshot(
            Set.of("a.A"),
            Set.of("i.X"),
            Set.of("a.A -> i.X"),
            Set.of("a.A -> i.X")
        );
        MatcherAssert.assertThat(
            "Identical snapshots should report no changes",
            new ArchitectureDiffText(snapshot, snapshot).value(),
            Matchers.is(String.format("%s%n", "No structural changes."))
        );
    }

    @Test
    void reportsSingleRelationshipAndClassRemoval() {
        MatcherAssert.assertThat(
            "Diff should report one added relationship and one removed class",
            new ArchitectureDiffText(
                new ArchitectureSnapshot(
                    Set.of("a.A", "b.B"),
                    Set.of(),
                    Set.of(),
                    Set.of()
                ),
                new ArchitectureSnapshot(
                    Set.of("a.A"),
                    Set.of("i.X"),
                    Set.of("a.A -> i.X"),
                    Set.of()
                )
            ).value(),
            Matchers.is(
                String.format(
                    "%s%n%s%n%s%n",
                    "+ 1 interface added",
                    "+ 1 relationship added",
                    "- 1 class removed"
                )
            )
        );
    }
}
