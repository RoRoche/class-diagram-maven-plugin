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

import java.util.TreeSet;
import org.cactoos.Scalar;

/**
 * Architecture snapshot text.
 *
 * @since 0.0.5
 */
public final class SnapshotText implements Scalar<String> {

    /**
     * Snapshot.
     */
    private final ArchitectureSnapshot snapshot;

    /**
     * New snapshot text.
     *
     * @param snapshot Snapshot
     */
    public SnapshotText(final ArchitectureSnapshot snapshot) {
        this.snapshot = snapshot;
    }

    @Override
    public String value() {
        final String separator = System.lineSeparator();
        final StringBuilder content = new StringBuilder(128);
        content.append("# class-diagram snapshot v1").append(separator);
        for (final String item : new TreeSet<>(this.snapshot.classes())) {
            content.append("class ").append(item).append(separator);
        }
        for (final String item : new TreeSet<>(this.snapshot.interfaces())) {
            content.append("interface ").append(item).append(separator);
        }
        for (final String item : new TreeSet<>(this.snapshot.relationships())) {
            content.append("relationship ").append(item).append(separator);
        }
        for (final String item : new TreeSet<>(this.snapshot.dependencies())) {
            content.append("dependency ").append(item).append(separator);
        }
        return content.toString();
    }
}
