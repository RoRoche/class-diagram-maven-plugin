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

import com.github.roroche.classdiagram.metadata.ClassGraphClasses;
import com.github.roroche.classdiagram.spec.DiagramSpec;
import java.io.IOException;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import org.cactoos.Scalar;
import org.cactoos.scalar.Unchecked;

/**
 * Scanned classes for each diagram specification.
 *
 * @since 0.0.5
 */
public final class ScannedDiagramSpecs implements Scalar<List<ScannedSpec>> {

    /**
     * Classpath entries.
     */
    private final List<String> classpath;

    /**
     * Diagram specifications.
     */
    private final Scalar<List<DiagramSpec>> specs;

    /**
     * Fail on empty scan.
     */
    private final boolean fail;

    /**
     * New scanned specifications.
     *
     * @param classpath Classpath entries
     * @param specs Diagram specifications
     * @param fail Fail when scan is empty
     */
    // @checkstyle ConstructorsCodeFreeCheck (20 lines)
    public ScannedDiagramSpecs(
        final List<String> classpath,
        final Scalar<List<DiagramSpec>> specs,
        final boolean fail
    ) {
        this.classpath = List.copyOf(classpath);
        this.specs = specs;
        this.fail = fail;
    }

    @Override
    public List<ScannedSpec> value() throws IOException {
        final List<DiagramSpec> configured = new Unchecked<>(this.specs).value();
        final List<ScannedSpec> scanned = new ArrayList<>(0);
        try (
            URLClassLoader loader = new Unchecked<>(
                new ClassLoaderOfClasspath(this.classpath)
            ).value()
        ) {
            for (final DiagramSpec spec : configured) {
                final List<Class<?>> found = new ClassGraphClasses(
                    spec,
                    this.classpath,
                    loader
                ).value();
                if (this.fail && found.isEmpty()) {
                    throw new IllegalStateException(
                        String.format("No classes found for diagram '%s'", spec.name())
                    );
                }
                scanned.add(new ScannedSpecification(spec, found));
            }
        }
        return List.copyOf(scanned);
    }
}
