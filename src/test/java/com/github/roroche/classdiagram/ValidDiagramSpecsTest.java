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
package com.github.roroche.classdiagram;

import com.github.roroche.classdiagram.configuration.MemberOptions;
import com.github.roroche.classdiagram.spec.DiagramSpec;
import java.nio.file.Path;
import org.cactoos.list.ListOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ValidDiagramSpecs}.
 *
 * @since 0.0.5
 */
final class ValidDiagramSpecsTest {

    @Test
    void acceptsValidSpecs() throws Exception {
        MatcherAssert.assertThat(
            "Valid specifications should be preserved",
            new ValidDiagramSpecs(
                () -> new ListOf<>(
                    new DiagramSpec(
                        "one",
                        new ListOf<>("com.acme"),
                        new ListOf<>(),
                        new ListOf<>(),
                        Path.of("target/one.puml"),
                        new MemberOptions()
                    )
                )
            ).value(),
            Matchers.hasSize(1)
        );
    }

    @Test
    void rejectsSpecsWithoutPackages() {
        MatcherAssert.assertThat(
            "Missing packages should be rejected",
            Assertions.assertThrows(
                IllegalArgumentException.class,
                ValidDiagramSpecsTest::invalidSpecs
            ).getMessage(),
            Matchers.is("Configure at least one package to analyze")
        );
    }

    @SuppressWarnings("PMD.UnnecessaryLocalRule")
    @Test
    void rejectsEmptySpecs() {
        final ValidDiagramSpecs specs = new ValidDiagramSpecs(ListOf::new);
        MatcherAssert.assertThat(
            "An empty specification list should be rejected",
            Assertions.assertThrows(
                IllegalArgumentException.class,
                specs::value
            ).getMessage(),
            Matchers.is("Configure at least one package to analyze")
        );
    }

    private static void invalidSpecs() throws Exception {
        new ValidDiagramSpecs(
            () -> new ListOf<>(
                new DiagramSpec(
                    "one",
                    new ListOf<>(),
                    new ListOf<>(),
                    new ListOf<>(),
                    Path.of("target/one.puml"),
                    new MemberOptions()
                )
            )
        ).value();
    }
}
