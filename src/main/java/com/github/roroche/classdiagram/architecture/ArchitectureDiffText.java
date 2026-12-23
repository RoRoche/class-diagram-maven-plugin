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

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.cactoos.Scalar;

/**
 * Architecture diff text.
 *
 * @since 0.0.6
 */
public final class ArchitectureDiffText implements Scalar<String> {

    /**
     * Baseline snapshot.
     */
    private final ArchitectureSnapshot baseline;

    /**
     * Current snapshot.
     */
    private final ArchitectureSnapshot current;

    /**
     * New architecture diff text.
     *
     * @param baseline Baseline snapshot
     * @param current Current snapshot
     */
    public ArchitectureDiffText(
        final ArchitectureSnapshot baseline,
        final ArchitectureSnapshot current
    ) {
        this.baseline = baseline;
        this.current = current;
    }

    // @checkstyle CyclomaticComplexityCheck (200 lines)
    // @checkstyle NPathComplexityCheck (200 lines)
    // @checkstyle AvoidInlineConditionalsCheck (200 lines)
    @Override
    @SuppressWarnings({
        "PMD.CognitiveComplexity",
        "PMD.NPathComplexity"
    })
    public String value() {
        final List<String> lines = new ArrayList<>(0);
        final Set<String> classadded = new TreeSet<>(this.current.classes());
        classadded.removeAll(this.baseline.classes());
        final Set<String> classremoved = new TreeSet<>(this.baseline.classes());
        classremoved.removeAll(this.current.classes());
        final Set<String> ifaceadded = new TreeSet<>(this.current.interfaces());
        ifaceadded.removeAll(this.baseline.interfaces());
        final Set<String> ifaceremoved = new TreeSet<>(this.baseline.interfaces());
        ifaceremoved.removeAll(this.current.interfaces());
        final Set<String> reladded = new TreeSet<>(this.current.relationships());
        reladded.removeAll(this.baseline.relationships());
        final Set<String> relremoved = new TreeSet<>(this.baseline.relationships());
        relremoved.removeAll(this.current.relationships());
        final Set<String> depadded = new TreeSet<>(this.current.dependencies());
        depadded.removeAll(this.baseline.dependencies());
        final Set<String> depremoved = new TreeSet<>(this.baseline.dependencies());
        depremoved.removeAll(this.current.dependencies());
        if (!classadded.isEmpty()) {
            lines.add(
                String.format(
                    "+ %d class%s added",
                    classadded.size(),
                    classadded.size() == 1 ? "" : "es"
                )
            );
        }
        if (!ifaceadded.isEmpty()) {
            lines.add(
                String.format(
                    "+ %d interface%s added",
                    ifaceadded.size(),
                    ifaceadded.size() == 1 ? "" : "s"
                )
            );
        }
        if (!reladded.isEmpty()) {
            lines.add(
                String.format(
                    "+ %d relationship%s added",
                    reladded.size(),
                    reladded.size() == 1 ? "" : "s"
                )
            );
        }
        if (!depadded.isEmpty()) {
            lines.add(
                String.format(
                    "+ %d direct dependenc%s added",
                    depadded.size(),
                    depadded.size() == 1 ? "y" : "ies"
                )
            );
        }
        if (!classremoved.isEmpty()) {
            lines.add(
                String.format(
                    "- %d class%s removed",
                    classremoved.size(),
                    classremoved.size() == 1 ? "" : "es"
                )
            );
        }
        if (!ifaceremoved.isEmpty()) {
            lines.add(
                String.format(
                    "- %d interface%s removed",
                    ifaceremoved.size(),
                    ifaceremoved.size() == 1 ? "" : "s"
                )
            );
        }
        if (!relremoved.isEmpty()) {
            lines.add(
                String.format(
                    "- %d relationship%s removed",
                    relremoved.size(),
                    relremoved.size() == 1 ? "" : "s"
                )
            );
        }
        if (!depremoved.isEmpty()) {
            lines.add(
                String.format(
                    "- %d direct dependenc%s removed",
                    depremoved.size(),
                    depremoved.size() == 1 ? "y" : "ies"
                )
            );
        }
        if (lines.isEmpty()) {
            lines.add("No structural changes.");
        }
        return String.format("%s%n", String.join(System.lineSeparator(), lines));
    }
}
