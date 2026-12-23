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

import com.github.roroche.classdiagram.configuration.DiagramConfiguration;
import com.github.roroche.classdiagram.matchers.MojoExecutionHasCause;
import com.github.roroche.classdiagram.matchers.MojoExecutionHasMessage;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.maven.artifact.DependencyResolutionRequiredException;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.cactoos.Scalar;
import org.cactoos.list.ListEnvelope;
import org.cactoos.list.ListOf;
import org.cactoos.map.MapEntry;
import org.cactoos.map.MapOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for {@link SnapshotMojo}.
 *
 * @since 0.0.5
 */
@SuppressWarnings("PMD.AvoidAccessibilityAlteration")
final class SnapshotMojoTest {

    @Test
    void rejectsMissingPackages(@TempDir final Path temp) {
        MatcherAssert.assertThat(
            "Missing packages should fail snapshot generation",
            new SnapshotMojoTest.Failure(
                new SnapshotMojoTest.Mojo(temp, new MavenProject()).value()
            ).value(),
            new MojoExecutionHasMessage(
                Matchers.is("Cannot snapshot architecture")
            )
        );
    }

    @Test
    void reportsClasspathResolutionFailure(@TempDir final Path temp) throws Exception {
        final SnapshotMojo mojo = new SnapshotMojoTest.Mojo(
            temp,
            new SnapshotMojoTest.BrokenProject()
        ).value();
        new SnapshotMojoTest.FieldAsList<String>(
            mojo,
            "packages"
        ).add("com.github.roroche.classdiagram");
        MatcherAssert.assertThat(
            "Classpath resolution failure should have a dedicated message",
            new SnapshotMojoTest.Failure(mojo).value(),
            new MojoExecutionHasMessage(
                Matchers.is("Cannot resolve project classpath")
            )
        );
    }

    @Test
    void rejectsPackageWithoutClasses(@TempDir final Path temp) throws Exception {
        final SnapshotMojo mojo = new SnapshotMojoTest.Mojo(
            temp,
            new SnapshotMojoTest.CompileProject()
        ).value();
        new SnapshotMojoTest.FieldAsList<String>(mojo, "packages").add("absent.example");
        new SnapshotMojoTest.Set(mojo, "failOnEmpty", true).run();
        MatcherAssert.assertThat(
            "An empty scan should report snapshot generation failure",
            new SnapshotMojoTest.Failure(mojo).value(),
            Matchers.allOf(
                new MojoExecutionHasMessage(
                    Matchers.is("Cannot snapshot architecture")
                ),
                new MojoExecutionHasCause(Matchers.instanceOf(IllegalStateException.class))
            )
        );
    }

    @Test
    void allowsEmptyScanWhenConfigured(@TempDir final Path temp) throws Exception {
        final SnapshotMojo mojo = new SnapshotMojoTest.Mojo(
            temp,
            new SnapshotMojoTest.CompileProject()
        ).value();
        new SnapshotMojoTest.FieldAsList<String>(mojo, "packages").add("absent.example");
        new SnapshotMojoTest.Set(mojo, "failOnEmpty", false).run();
        mojo.execute();
        MatcherAssert.assertThat(
            "Empty scans should be accepted when failOnEmpty is disabled",
            Files.readString(temp.resolve("class-diagram.snapshot.txt")),
            Matchers.is(String.format("%s%n", "# class-diagram snapshot v1"))
        );
    }

    @Test
    void rejectsNamedDiagramWithoutPackages(@TempDir final Path temp) throws Exception {
        final SnapshotMojo mojo = new SnapshotMojoTest.Mojo(
            temp,
            new SnapshotMojoTest.CompileProject()
        ).value();
        new SnapshotMojoTest.FieldAsList<DiagramConfiguration>(mojo, "diagrams").add(
            new DiagramConfiguration()
        );
        MatcherAssert.assertThat(
            "Named diagram without packages should fail snapshot generation",
            new SnapshotMojoTest.Failure(mojo).value(),
            Matchers.allOf(
                new MojoExecutionHasMessage(
                    Matchers.is("Cannot snapshot architecture")
                ),
                new MojoExecutionHasCause(
                    Matchers.hasProperty(
                        "message",
                        Matchers.is("Configure at least one package to analyze")
                    )
                )
            )
        );
    }

    @Test
    void generatesSnapshotFile(@TempDir final Path temp) throws Exception {
        final SnapshotMojo mojo = new SnapshotMojoTest.Mojo(
            temp,
            new SnapshotMojoTest.CompileProject()
        ).value();
        final SnapshotMojoTest.RecordingLog log = new SnapshotMojoTest.RecordingLog();
        mojo.setLog(log);
        new SnapshotMojoTest.FieldAsList<String>(mojo, "packages").add(
            "com.github.roroche.classdiagram"
        );
        new SnapshotMojoTest.Set(mojo, "failOnEmpty", true).run();
        mojo.execute();
        MatcherAssert.assertThat(
            "Snapshot goal should create and log snapshot generation",
            new MapOf<String, Object>(
                new MapEntry<>(
                    "generated",
                    Matchers.allOf(
                        Matchers.containsString("# class-diagram snapshot v1"),
                        Matchers.containsString(
                            "class com.github.roroche.classdiagram.GenerateMojo"
                        )
                    ).matches(
                        Files.readString(temp.resolve("class-diagram.snapshot.txt"))
                    )
                ),
                new MapEntry<>("infos", log.infos())
            ),
            Matchers.is(
                new MapOf<String, Object>(
                    new MapEntry<>("generated", true),
                    new MapEntry<>(
                        "infos",
                        new ListOf<>(
                            String.format(
                                "Generated %s",
                                temp.resolve("class-diagram.snapshot.txt")
                            )
                        )
                    )
                )
            )
        );
    }

    private static final class FieldAsList<T> extends ListEnvelope<T> {

        @SuppressWarnings("unchecked")
        private FieldAsList(final SnapshotMojo mojo, final String name) throws Exception {
            super(
                ((Scalar<List<T>>) () -> {
                    final Field field = SnapshotMojo.class.getDeclaredField(name);
                    field.setAccessible(true);
                    return (List<T>) field.get(mojo);
                }).value()
            );
        }
    }

    private record Mojo(Path temp, MavenProject project) implements Scalar<SnapshotMojo> {

        @Override
        public SnapshotMojo value() {
            final SnapshotMojo mojo = new SnapshotMojo();
            new SnapshotMojoTest.Set(mojo, "project", this.project).run();
            new SnapshotMojoTest.Set(mojo, "outputDirectory", this.temp.toFile()).run();
            new SnapshotMojoTest.Set(
                mojo,
                "snapshotFile",
                this.temp.resolve("class-diagram.snapshot.txt").toFile()
            ).run();
            return mojo;
        }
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
        private final SnapshotMojo mojo;

        /**
         * Field name.
         */
        private final String name;

        /**
         * Field value.
         */
        private final Object value;

        private Set(final SnapshotMojo mojo, final String name, final Object value) {
            this.mojo = mojo;
            this.name = name;
            this.value = value;
        }

        @Override
        public void run() {
            try {
                final Field field = SnapshotMojo.class.getDeclaredField(this.name);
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
    private static final class Failure implements Scalar<MojoExecutionException> {

        /**
         * Mojo to execute.
         */
        private final SnapshotMojo mojo;

        private Failure(final SnapshotMojo mojo) {
            this.mojo = mojo;
        }

        @Override
        public MojoExecutionException value() {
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
     * Broken project fixture.
     *
     * @since 0.0.5
     */
    private static final class BrokenProject extends MavenProject {

        @Override
        public List<String> getCompileClasspathElements()
            throws DependencyResolutionRequiredException {
            throw new DependencyResolutionRequiredException(null);
        }

        @Override
        public List<String> getRuntimeClasspathElements()
            throws DependencyResolutionRequiredException {
            throw new DependencyResolutionRequiredException(null);
        }
    }

    /**
     * Compilable project fixture.
     *
     * @since 0.0.5
     */
    private static final class CompileProject extends MavenProject {

        @Override
        public List<String> getCompileClasspathElements() {
            return new ListOf<>(
                System.getProperty("java.class.path").split(File.pathSeparator)
            );
        }

        @Override
        public List<String> getRuntimeClasspathElements() {
            return new ArrayList<>(0);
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
