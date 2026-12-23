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

import com.github.roroche.classdiagram.architecture.ArchitectureDiffText;
import com.github.roroche.classdiagram.architecture.ArchitectureSnapshot;
import com.github.roroche.classdiagram.architecture.ParsedSnapshot;
import com.github.roroche.classdiagram.files.GeneratedDiagram;
import com.github.roroche.eorules.SuppressEoRule;
import java.io.File;
import java.io.IOException;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * Compare two architecture snapshots and produce a human-readable summary.
 *
 * @since 0.0.6
 */
@Mojo(name = "diff", threadSafe = true)
@SuppressEoRule(SuppressEoRule.FIELDS_FINAL)
// @checkstyle MemberNameCheck (500 lines)
// @checkstyle LineLengthCheck (500 lines)
public final class DiffMojo extends AbstractMojo {

    /**
     * Baseline snapshot file.
     */
    @Parameter(
        property = "classDiagram.baselineSnapshot",
        defaultValue = "${project.build.directory}/class-diagrams/class-diagram-baseline.snapshot.txt",
        required = true
    )
    private File baselineSnapshot;

    /**
     * Current snapshot file.
     */
    @Parameter(
        property = "classDiagram.snapshotFile",
        defaultValue = "${project.build.directory}/class-diagrams/class-diagram.snapshot.txt",
        required = true
    )
    private File snapshotFile;

    /**
     * Diff output file.
     */
    @Parameter(
        property = "classDiagram.diffFile",
        defaultValue = "${project.build.directory}/class-diagrams/class-diagram.diff.txt",
        required = true
    )
    private File diffFile;

    /**
     * Fail build when a structural change is detected.
     */
    @Parameter(defaultValue = "false")
    private boolean failOnChange;

    /**
     * Empty constructor for Maven.
     */
    public DiffMojo() {
        // Empty constructor for Maven
    }

    @Override
    public void execute() throws MojoExecutionException {
        try {
            final ArchitectureSnapshot baseline = new ParsedSnapshot(
                this.baselineSnapshot.toPath()
            ).value();
            final ArchitectureSnapshot current = new ParsedSnapshot(
                this.snapshotFile.toPath()
            ).value();
            final String content = new ArchitectureDiffText(baseline, current).value();
            this.getLog().info(
                String.format(
                    "Generated %s",
                    new GeneratedDiagram(() -> content, this.diffFile.toPath()).value()
                )
            );
            this.getLog().info(content.trim());
            if (this.failOnChange && !baseline.equals(current)) {
                throw new MojoExecutionException(
                    "Architecture differences detected"
                );
            }
        } catch (final IOException | IllegalArgumentException err) {
            throw new MojoExecutionException(
                "Cannot diff architecture snapshot",
                err
            );
        }
    }
}
