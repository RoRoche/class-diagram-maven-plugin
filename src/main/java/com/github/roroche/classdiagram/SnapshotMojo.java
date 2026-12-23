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

import com.github.roroche.classdiagram.architecture.ArchitectureSnapshot;
import com.github.roroche.classdiagram.architecture.ReflectedArchitectureSnapshot;
import com.github.roroche.classdiagram.architecture.SnapshotText;
import com.github.roroche.classdiagram.configuration.DiagramConfiguration;
import com.github.roroche.classdiagram.configuration.MemberOptions;
import com.github.roroche.classdiagram.files.GeneratedDiagram;
import com.github.roroche.classdiagram.metadata.ClassGraphClasses;
import com.github.roroche.classdiagram.metadata.Classpath;
import com.github.roroche.classdiagram.spec.DiagramSpec;
import com.github.roroche.classdiagram.spec.DiagramSpecs;
import com.github.roroche.eorules.SuppressEoRule;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.apache.maven.artifact.DependencyResolutionRequiredException;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.project.MavenProject;
import org.cactoos.Func;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.scalar.Or;
import org.cactoos.scalar.Unchecked;

/**
 * Generate a structural architecture snapshot from compiled project classes.
 *
 * @since 0.0.6
 */
@Mojo(
    name = "snapshot",
    defaultPhase = LifecyclePhase.PROCESS_CLASSES,
    requiresDependencyResolution = ResolutionScope.COMPILE_PLUS_RUNTIME,
    threadSafe = true
)
@SuppressEoRule(SuppressEoRule.FIELDS_FINAL)
@SuppressWarnings("PMD.ConstructorShouldDoInitialization")
// @checkstyle MemberNameCheck (500 lines)
public final class SnapshotMojo extends AbstractMojo {

    /**
     * Maven project.
     */
    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    private MavenProject project;

    /**
     * Packages for simple configuration.
     */
    @Parameter(property = "classDiagram.packages")
    private final List<String> packages = new ArrayList<>(0);

    /**
     * Excluded packages for simple configuration.
     */
    @Parameter
    private final List<String> excludePackages = new ArrayList<>(0);

    /**
     * Excluded class-name patterns for simple configuration.
     */
    @Parameter
    private final List<String> excludeClasses = new ArrayList<>(0);

    /**
     * Explicit named diagrams.
     */
    @Parameter
    private final List<DiagramConfiguration> diagrams = new ArrayList<>(0);

    /**
     * Default output directory.
     */
    @Parameter(
        defaultValue = "${project.build.directory}/class-diagrams",
        required = true
    )
    private File outputDirectory;

    /**
     * Generate one file per configured package.
     */
    @Parameter(defaultValue = "false")
    private boolean perPackage;

    /**
     * Fail when no class matches a diagram.
     */
    @Parameter(defaultValue = "true")
    private boolean failOnEmpty;

    /**
     * Snapshot output file.
     */
    @Parameter(
        property = "classDiagram.snapshotFile",
        defaultValue = "${project.build.directory}/class-diagrams/class-diagram.snapshot.txt",
        required = true
    )
    private File snapshotFile;

    /**
     * Empty constructor for Maven.
     */
    public SnapshotMojo() {
        // Empty constructor for Maven
    }

    @Override
    public void execute() throws MojoExecutionException {
        try {
            final List<DiagramSpec> specs = new DiagramSpecs(
                this.packages,
                this.excludePackages,
                this.excludeClasses,
                this.diagrams,
                this.outputDirectory,
                "class-diagram.puml",
                this.perPackage,
                new MemberOptions()
            ).value();
            boolean missing = specs.isEmpty();
            if (!missing) {
                missing = new Unchecked<>(
                    new Or(
                        (Func<DiagramSpec, Boolean>) item -> item.packages().isEmpty(),
                        specs
                    )
                ).value();
            }
            if (missing) {
                throw new IllegalArgumentException(
                    "Configure at least one package to analyze"
                );
            }
            final List<String> classpath = new Classpath(this.project);
            try (
                URLClassLoader loader = new URLClassLoader(
                    new ListOf<>(
                        new Mapped<>(
                            entry -> Path.of(entry).toUri().toURL(),
                            classpath
                        )
                    ).toArray(URL[]::new),
                    Thread.currentThread().getContextClassLoader()
                )
            ) {
                final Set<String> classes = new TreeSet<>();
                final Set<String> interfaces = new TreeSet<>();
                final Set<String> rels = new TreeSet<>();
                final Set<String> dependencies = new TreeSet<>();
                for (final DiagramSpec spec : specs) {
                    final List<Class<?>> found = new ClassGraphClasses(
                        spec,
                        classpath,
                        loader
                    ).value();
                    if (this.failOnEmpty && found.isEmpty()) {
                        throw new IllegalStateException(
                            String.format(
                                "No classes found for diagram '%s'",
                                spec.name()
                            )
                        );
                    }
                    final ArchitectureSnapshot snapshot = new ReflectedArchitectureSnapshot(
                        found
                    ).value();
                    classes.addAll(snapshot.classes());
                    interfaces.addAll(snapshot.interfaces());
                    rels.addAll(snapshot.relationships());
                    dependencies.addAll(snapshot.dependencies());
                }
                this.getLog().info(
                    String.format(
                        "Generated %s",
                        new GeneratedDiagram(
                            () -> new SnapshotText(
                                new ArchitectureSnapshot(
                                    classes,
                                    interfaces,
                                    rels,
                                    dependencies
                                )
                            ).value(),
                            this.snapshotFile.toPath()
                        ).value()
                    )
                );
            }
        } catch (final DependencyResolutionRequiredException err) {
            throw new MojoExecutionException("Cannot resolve project classpath", err);
        } catch (
            final IOException | IllegalArgumentException | IllegalStateException err
        ) {
            throw new MojoExecutionException("Cannot snapshot architecture", err);
        }
    }
}
