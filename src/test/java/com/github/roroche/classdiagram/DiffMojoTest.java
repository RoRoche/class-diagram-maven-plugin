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

import com.github.roroche.classdiagram.matchers.MojoExecutionHasCause;
import com.github.roroche.classdiagram.matchers.MojoExecutionHasMessage;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.logging.Log;
import org.cactoos.list.ListOf;
import org.cactoos.map.MapEntry;
import org.cactoos.map.MapOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for {@link DiffMojo}.
 *
 * @since 0.0.5
 */
@SuppressWarnings("PMD.AvoidAccessibilityAlteration")
final class DiffMojoTest {

    @Test
    void generatesNoChangeDiff(@TempDir final Path temp) throws Exception {
        final Path baseline = temp.resolve("baseline.snapshot.txt");
        final Path snapshot = temp.resolve("snapshot.snapshot.txt");
        final Path diff = temp.resolve("diff.txt");
        Files.writeString(
            baseline,
            String.format("%s%n%s%n", "# class-diagram snapshot v1", "class a.A")
        );
        Files.writeString(
            snapshot,
            String.format("%s%n%s%n", "# class-diagram snapshot v1", "class a.A")
        );
        final DiffMojo mojo = new DiffMojo();
        final DiffMojoTest.RecordingLog log = new DiffMojoTest.RecordingLog();
        mojo.setLog(log);
        new DiffMojoTest.Set(mojo, "baselineSnapshot", baseline.toFile()).run();
        new DiffMojoTest.Set(mojo, "snapshotFile", snapshot.toFile()).run();
        new DiffMojoTest.Set(mojo, "diffFile", diff.toFile()).run();
        new DiffMojoTest.Set(mojo, "failOnChange", false).run();
        mojo.execute();
        MatcherAssert.assertThat(
            "Diff goal should produce and log a no-change report",
            new MapOf<String, Object>(
                new MapEntry<>("content", Files.readString(diff)),
                new MapEntry<>("infos", log.infos())
            ),
            Matchers.is(
                new MapOf<String, Object>(
                    new MapEntry<>("content", String.format("%s%n", "No structural changes.")),
                    new MapEntry<>(
                        "infos",
                        new ListOf<>(
                            String.format("Generated %s", diff),
                            "No structural changes."
                        )
                    )
                )
            )
        );
    }

    @Test
    void failsWhenRequestedAndChangesExist(@TempDir final Path temp) throws Exception {
        final Path baseline = temp.resolve("baseline.snapshot.txt");
        final Path snapshot = temp.resolve("snapshot.snapshot.txt");
        final Path diff = temp.resolve("diff.txt");
        Files.writeString(
            baseline,
            String.format("%s%n%s%n", "# class-diagram snapshot v1", "class a.A")
        );
        Files.writeString(
            snapshot,
            String.format(
                "%s%n%s%n%s%n",
                "# class-diagram snapshot v1",
                "class a.A",
                "interface i.X"
            )
        );
        final DiffMojo mojo = new DiffMojo();
        new DiffMojoTest.Set(mojo, "baselineSnapshot", baseline.toFile()).run();
        new DiffMojoTest.Set(mojo, "snapshotFile", snapshot.toFile()).run();
        new DiffMojoTest.Set(mojo, "diffFile", diff.toFile()).run();
        new DiffMojoTest.Set(mojo, "failOnChange", true).run();
        MatcherAssert.assertThat(
            "Diff goal should fail when changes are detected and failOnChange is true",
            new DiffMojoTest.Failure(mojo).value(),
            new MojoExecutionHasMessage(
                Matchers.is("Architecture differences detected")
            )
        );
    }

    @Test
    void allowsNoChangeWhenFailOnChangeEnabled(@TempDir final Path temp) throws Exception {
        final Path baseline = temp.resolve("baseline.snapshot.txt");
        final Path snapshot = temp.resolve("snapshot.snapshot.txt");
        final Path diff = temp.resolve("diff.txt");
        Files.writeString(
            baseline,
            String.format("%s%n%s%n", "# class-diagram snapshot v1", "class a.A")
        );
        Files.writeString(
            snapshot,
            String.format("%s%n%s%n", "# class-diagram snapshot v1", "class a.A")
        );
        final DiffMojo mojo = new DiffMojo();
        new DiffMojoTest.Set(mojo, "baselineSnapshot", baseline.toFile()).run();
        new DiffMojoTest.Set(mojo, "snapshotFile", snapshot.toFile()).run();
        new DiffMojoTest.Set(mojo, "diffFile", diff.toFile()).run();
        new DiffMojoTest.Set(mojo, "failOnChange", true).run();
        mojo.execute();
        MatcherAssert.assertThat(
            "No-change diff should still be written when failOnChange is enabled",
            Files.readString(diff),
            Matchers.is(String.format("%s%n", "No structural changes."))
        );
    }

    @Test
    void reportsSnapshotReadFailure(@TempDir final Path temp) {
        final DiffMojo mojo = new DiffMojo();
        new DiffMojoTest.Set(
            mojo,
            "baselineSnapshot",
            temp.resolve("missing-baseline.snapshot.txt").toFile()
        ).run();
        new DiffMojoTest.Set(
            mojo,
            "snapshotFile",
            temp.resolve("missing-current.snapshot.txt").toFile()
        ).run();
        new DiffMojoTest.Set(mojo, "diffFile", temp.resolve("diff.txt").toFile()).run();
        MatcherAssert.assertThat(
            "Missing snapshot files should fail with a dedicated message",
            new DiffMojoTest.Failure(mojo).value(),
            Matchers.allOf(
                new MojoExecutionHasMessage(
                    Matchers.is("Cannot diff architecture snapshot")
                ),
                new MojoExecutionHasCause(Matchers.instanceOf(Exception.class))
            )
        );
    }

    /**
     * Assignment to a mojo field.
     *
     * @since 0.0.5
     */
    private static final class Set implements Runnable {

        /**
         * Mojo to configure.
         */
        private final DiffMojo mojo;

        /**
         * Field name.
         */
        private final String name;

        /**
         * Field value.
         */
        private final Object value;

        private Set(final DiffMojo mojo, final String name, final Object value) {
            this.mojo = mojo;
            this.name = name;
            this.value = value;
        }

        @Override
        public void run() {
            try {
                final Field field = DiffMojo.class.getDeclaredField(this.name);
                field.setAccessible(true);
                field.set(this.mojo, this.value);
            } catch (final ReflectiveOperationException err) {
                throw new IllegalStateException(
                    String.format("Cannot set mojo field %s", this.name), err
                );
            }
        }
    }

    /**
     * Failure from mojo execution.
     *
     * @since 0.0.5
     */
    private static final class Failure {

        /**
         * Mojo to execute.
         */
        private final DiffMojo mojo;

        private Failure(final DiffMojo mojo) {
            this.mojo = mojo;
        }

        MojoExecutionException value() {
            MojoExecutionException failure;
            try {
                this.mojo.execute();
                failure = new MojoExecutionException("No exception");
            } catch (final MojoExecutionException err) {
                failure = err;
            }
            return failure;
        }
    }

    /**
     * Recording log.
     *
     * @since 0.0.5
     */
    private static final class RecordingLog implements Log {

        /**
         * Info messages.
         */
        private final List<String> infos = new ArrayList<>(0);

        @Override
        public boolean isDebugEnabled() {
            return false;
        }

        @Override
        public void debug(final CharSequence content) {
            // Not used in these tests.
        }

        @Override
        public void debug(final CharSequence content, final Throwable error) {
            // Not used in these tests.
        }

        @Override
        public void debug(final Throwable error) {
            // Not used in these tests.
        }

        @Override
        public boolean isInfoEnabled() {
            return true;
        }

        @Override
        public void info(final CharSequence content) {
            this.infos.add(content.toString());
        }

        @Override
        public void info(final CharSequence content, final Throwable error) {
            this.info(content);
        }

        @Override
        public void info(final Throwable error) {
            this.info(Optional.ofNullable(error.getMessage()).orElse(error.toString()));
        }

        @Override
        public boolean isWarnEnabled() {
            return false;
        }

        @Override
        public void warn(final CharSequence content) {
            // Not used in these tests.
        }

        @Override
        public void warn(final CharSequence content, final Throwable error) {
            // Not used in these tests.
        }

        @Override
        public void warn(final Throwable error) {
            // Not used in these tests.
        }

        @Override
        public boolean isErrorEnabled() {
            return false;
        }

        @Override
        public void error(final CharSequence content) {
            // Not used in these tests.
        }

        @Override
        public void error(final CharSequence content, final Throwable error) {
            // Not used in these tests.
        }

        @Override
        public void error(final Throwable error) {
            // Not used in these tests.
        }

        List<String> infos() {
            return List.copyOf(this.infos);
        }
    }
}
