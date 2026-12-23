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
import org.cactoos.list.ListOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ReflectedArchitectureSnapshot}.
 *
 * @since 0.0.5
 */
final class ReflectedArchitectureSnapshotTest {

    @Test
    void extractsTypesRelationsAndDependencies() {
        final ArchitectureSnapshot snapshot = new ReflectedArchitectureSnapshot(
            new ListOf<>(
                ReflectedArchitectureSnapshotTest.Parent.class,
                ReflectedArchitectureSnapshotTest.Contract.class,
                ReflectedArchitectureSnapshotTest.Child.class
            )
        ).value();
        final String parent = ReflectedArchitectureSnapshotTest.Parent.class.getName();
        final String contract = ReflectedArchitectureSnapshotTest.Contract.class.getName();
        final String child = ReflectedArchitectureSnapshotTest.Child.class.getName();
        MatcherAssert.assertThat(
            "Snapshot should expose classes, interfaces, relationships and dependencies",
            snapshot,
            Matchers.is(
                new ArchitectureSnapshot(
                    Set.of(child, parent),
                    Set.of(contract),
                    Set.of(
                        String.format("%s -> %s", child, contract),
                        String.format("%s -> %s", child, parent)
                    ),
                    Set.of(
                        String.format("%s -> %s", contract, parent),
                        String.format("%s -> %s", child, contract),
                        String.format("%s -> %s", child, parent)
                    )
                )
            )
        );
    }

    @Test
    void ignoresPrimitiveAndExternalTypes() {
        MatcherAssert.assertThat(
            "Primitive and external references should not create dependencies",
            new ReflectedArchitectureSnapshot(
                new ListOf<>(ReflectedArchitectureSnapshotTest.OnlyPrimitive.class)
            ).value().dependencies(),
            Matchers.empty()
        );
    }

    @Test
    void tracksFieldArrayDependencies() {
        MatcherAssert.assertThat(
            "Field arrays should map to component dependencies",
            new ReflectedArchitectureSnapshot(
                new ListOf<>(
                    ReflectedArchitectureSnapshotTest.Parent.class,
                    ReflectedArchitectureSnapshotTest.FieldOnlyArrayHolder.class
                )
            ).value().dependencies(),
            Matchers.is(
                Set.of(
                    String.format(
                        "%s -> %s",
                        ReflectedArchitectureSnapshotTest.FieldOnlyArrayHolder.class.getName(),
                        ReflectedArchitectureSnapshotTest.Parent.class.getName()
                    )
                )
            )
        );
    }

    @Test
    void tracksMethodReturnArrayDependencies() {
        MatcherAssert.assertThat(
            "Method return arrays should map to component dependencies",
            new ReflectedArchitectureSnapshot(
                new ListOf<>(
                    ReflectedArchitectureSnapshotTest.Parent.class,
                    ReflectedArchitectureSnapshotTest.ReturnArrayHolder.class
                )
            ).value().dependencies(),
            Matchers.is(
                Set.of(
                    String.format(
                        "%s -> %s",
                        ReflectedArchitectureSnapshotTest.ReturnArrayHolder.class.getName(),
                        ReflectedArchitectureSnapshotTest.Parent.class.getName()
                    )
                )
            )
        );
    }

    @Test
    void tracksMethodParameterArrayDependencies() {
        MatcherAssert.assertThat(
            "Method parameter arrays should map to component dependencies",
            new ReflectedArchitectureSnapshot(
                new ListOf<>(
                    ReflectedArchitectureSnapshotTest.Parent.class,
                    ReflectedArchitectureSnapshotTest.ParameterArrayHolder.class
                )
            ).value().dependencies(),
            Matchers.is(
                Set.of(
                    String.format(
                        "%s -> %s",
                        ReflectedArchitectureSnapshotTest.ParameterArrayHolder.class.getName(),
                        ReflectedArchitectureSnapshotTest.Parent.class.getName()
                    )
                )
            )
        );
    }

    @Test
    void tracksConstructorArrayDependenciesAndSkipsSelfDependencies() {
        MatcherAssert.assertThat(
            "Constructor arrays should map to component dependencies",
            new ReflectedArchitectureSnapshot(
                new ListOf<>(
                    ReflectedArchitectureSnapshotTest.Parent.class,
                    ReflectedArchitectureSnapshotTest.ConstructorArrayHolder.class
                )
            ).value().dependencies(),
            Matchers.is(
                Set.of(
                    String.format(
                        "%s -> %s",
                        ReflectedArchitectureSnapshotTest.ConstructorArrayHolder.class
                            .getName(),
                        ReflectedArchitectureSnapshotTest.Parent.class.getName()
                    )
                )
            )
        );
    }

    @Test
    void ignoresExternalObjectTypes() {
        MatcherAssert.assertThat(
            "External object types should not create dependencies",
            new ReflectedArchitectureSnapshot(
                new ListOf<>(ReflectedArchitectureSnapshotTest.ExternalObjectHolder.class)
            ).value().dependencies(),
            Matchers.empty()
        );
    }

    /**
     * Contract fixture.
     *
     * @since 0.0.5
     */
    @FunctionalInterface
    private interface Contract {

        @SuppressWarnings("unused")
        Parent run(Contract value);
    }

    /**
     * Parent fixture.
     *
     * @since 0.0.5
     */
    @SuppressWarnings("PMD.JUnitTestClassShouldBeFinal")
    private static class Parent {

        @SuppressWarnings("unused")
        Parent ping() {
            return this;
        }
    }

    /**
     * Child fixture.
     *
     * @since 0.0.5
     */
    private static final class Child extends Parent implements Contract {

        /**
         * Fixture field.
         */
        private final Parent value;

        @SuppressWarnings("unused")
        Child(final Parent value) {
            this.value = value;
        }

        @Override
        public Parent run(final Contract unused) {
            return this.value;
        }
    }

    /**
     * Primitive-only fixture.
     *
     * @since 0.0.5
     */
    private static final class OnlyPrimitive {

        /**
         * Fixture field.
         */
        private int number;

        @SuppressWarnings("unused")
        int value() {
            return this.number;
        }
    }

    /**
     * Array fixture.
     *
     * @since 0.0.5
     */
    private static final class FieldOnlyArrayHolder {

        /**
         * Parent array fixture.
         */
        private final ReflectedArchitectureSnapshotTest.Parent[] values =
            new ReflectedArchitectureSnapshotTest.Parent[0];

        @SuppressWarnings("unused")
        int size() {
            return this.values.length;
        }
    }

    /**
     * Return array fixture.
     *
     * @since 0.0.5
     */
    private static final class ReturnArrayHolder {

        @SuppressWarnings("unused")
        ReflectedArchitectureSnapshotTest.Parent[] values() {
            return new ReflectedArchitectureSnapshotTest.Parent[0];
        }
    }

    /**
     * Parameter array fixture.
     *
     * @since 0.0.5
     */
    private static final class ParameterArrayHolder {

        @SuppressWarnings("unused")
        void accept(
            final ReflectedArchitectureSnapshotTest.Parent[] parents,
            final int marker
        ) {
            // Fixture method.
        }
    }

    /**
     * Constructor array fixture.
     *
     * @since 0.0.5
     */
    private static final class ConstructorArrayHolder {

        @SuppressWarnings("unused")
        ConstructorArrayHolder(
            final ReflectedArchitectureSnapshotTest.ConstructorArrayHolder[] selfs,
            final ReflectedArchitectureSnapshotTest.Parent[] parents,
            final int marker
        ) {
            // Fixture constructor.
        }
    }

    /**
     * External object fixture.
     *
     * @since 0.0.5
     */
    private static final class ExternalObjectHolder {

        /**
         * External type fixture.
         */
        private final String label = "";

        @SuppressWarnings("unused")
        String label() {
            return this.label;
        }
    }
}
