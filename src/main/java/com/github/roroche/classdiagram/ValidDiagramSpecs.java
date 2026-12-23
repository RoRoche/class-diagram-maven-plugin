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

import com.github.roroche.classdiagram.spec.DiagramSpec;
import java.util.List;
import org.cactoos.Scalar;

/**
 * Valid diagram specifications.
 *
 * @since 0.0.6
 */
public final class ValidDiagramSpecs implements Scalar<List<DiagramSpec>> {

    /**
     * Raw specifications.
     */
    private final Scalar<List<DiagramSpec>> specs;

    /**
     * New validated specifications.
     *
     * @param specs Raw specifications
     */
    public ValidDiagramSpecs(final Scalar<List<DiagramSpec>> specs) {
        this.specs = specs;
    }

    @Override
    public List<DiagramSpec> value() throws Exception {
        final List<DiagramSpec> value = this.specs.value();
        boolean invalid = value.isEmpty();
        if (!invalid) {
            invalid = ValidDiagramSpecs.hasSpecWithoutPackage(value);
        }
        if (invalid) {
            throw new IllegalArgumentException(
                "Configure at least one package to analyze"
            );
        }
        return value;
    }

    private static boolean hasSpecWithoutPackage(final List<DiagramSpec> values) {
        boolean found = false;
        for (final DiagramSpec spec : values) {
            if (spec.packages().isEmpty()) {
                found = true;
                break;
            }
        }
        return found;
    }
}
