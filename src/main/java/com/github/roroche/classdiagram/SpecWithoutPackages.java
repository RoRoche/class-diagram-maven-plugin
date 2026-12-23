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
 * Whether a specification list contains a diagram without package.
 *
 * @since 0.0.5
 */
public final class SpecWithoutPackages implements Scalar<Boolean> {

    /**
     * Specifications.
     */
    private final List<DiagramSpec> specs;

    /**
     * New package checker.
     *
     * @param specs Specifications
     */
    // @checkstyle ConstructorsCodeFreeCheck (3 lines)
    public SpecWithoutPackages(final List<DiagramSpec> specs) {
        this.specs = List.copyOf(specs);
    }

    @Override
    public Boolean value() {
        boolean found = false;
        for (final DiagramSpec spec : this.specs) {
            if (spec.packages().isEmpty()) {
                found = true;
                break;
            }
        }
        return found;
    }
}
