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

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.List;
import org.cactoos.Scalar;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;

/**
 * URL class loader for a classpath.
 *
 * @since 0.0.6
 */
public final class ClassLoaderOfClasspath implements Scalar<URLClassLoader> {

    /**
     * Classpath entries.
     */
    private final List<String> entries;

    /**
     * New class loader from classpath.
     *
     * @param entries Classpath entries
     */
    // @checkstyle ConstructorsCodeFreeCheck (3 lines)
    public ClassLoaderOfClasspath(final List<String> entries) {
        this.entries = List.copyOf(entries);
    }

    @Override
    public URLClassLoader value() throws Exception {
        return new URLClassLoader(
            new ListOf<>(
                new Mapped<>(
                    entry -> Path.of(entry).toUri().toURL(),
                    this.entries
                )
            ).toArray(URL[]::new),
            Thread.currentThread().getContextClassLoader()
        );
    }
}
