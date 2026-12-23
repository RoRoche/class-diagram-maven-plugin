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
 * @since 0.0.5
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

    @Override
    public String value() {
        final List<String> lines = new ArrayList<>(0);
        final Set<String> classadded = new TreeSet<>(this.current.classes());
        classadded.removeAll(this.baseline.classes());
        final Set<String> ifaceadded = new TreeSet<>(this.current.interfaces());
        ifaceadded.removeAll(this.baseline.interfaces());
        final Set<String> reladded = new TreeSet<>(this.current.relationships());
        reladded.removeAll(this.baseline.relationships());
        final Set<String> depadded = new TreeSet<>(this.current.dependencies());
        depadded.removeAll(this.baseline.dependencies());
        final Set<String> classremoved = new TreeSet<>(this.baseline.classes());
        classremoved.removeAll(this.current.classes());
        final Set<String> ifaceremoved = new TreeSet<>(this.baseline.interfaces());
        ifaceremoved.removeAll(this.current.interfaces());
        final Set<String> relremoved = new TreeSet<>(this.baseline.relationships());
        relremoved.removeAll(this.current.relationships());
        final Set<String> depremoved = new TreeSet<>(this.baseline.dependencies());
        depremoved.removeAll(this.current.dependencies());
        this.addChangeLine(
            lines,
            '+',
            classadded,
            "class",
            "",
            "es"
        );
        this.addChangeLine(
            lines,
            '+',
            ifaceadded,
            "interface",
            "",
            "s"
        );
        this.addChangeLine(
            lines,
            '+',
            reladded,
            "relationship",
            "",
            "s"
        );
        this.addChangeLine(
            lines,
            '+',
            depadded,
            "direct dependenc",
            "y",
            "ies"
        );
        this.addChangeLine(
            lines,
            '-',
            classremoved,
            "class",
            "",
            "es"
        );
        this.addChangeLine(
            lines,
            '-',
            ifaceremoved,
            "interface",
            "",
            "s"
        );
        this.addChangeLine(
            lines,
            '-',
            relremoved,
            "relationship",
            "",
            "s"
        );
        this.addChangeLine(
            lines,
            '-',
            depremoved,
            "direct dependenc",
            "y",
            "ies"
        );
        if (lines.isEmpty()) {
            lines.add("No structural changes.");
        }
        return String.format("%s%n", String.join(System.lineSeparator(), lines));
    }

    // @checkstyle ParameterNumberCheck (30 lines)
    // @checkstyle NonStaticMethodCheck (30 lines)
    void addChangeLine(
        final List<String> lines,
        final char marker,
        final Set<String> changes,
        final String label,
        final String singularsuffix,
        final String pluralsuffix
    ) {
        if (!changes.isEmpty()) {
            final String suffix;
            if (changes.size() == 1) {
                suffix = singularsuffix;
            } else {
                suffix = pluralsuffix;
            }
            final String verb;
            if (marker == '+') {
                verb = "added";
            } else {
                verb = "removed";
            }
            lines.add(
                String.format(
                    "%s %d %s%s %s",
                    marker,
                    changes.size(),
                    label,
                    suffix,
                    verb
                )
            );
        }
    }
}
