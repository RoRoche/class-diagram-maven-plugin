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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.cactoos.Scalar;

/**
 * Architecture snapshot derived from classes.
 *
 * @since 0.0.5
 */
public final class ReflectedArchitectureSnapshot implements Scalar<ArchitectureSnapshot> {

    /**
     * Relationship/dependency line format.
     */
    private final String line;

    /**
     * Classes to inspect.
     */
    private final List<Class<?>> types;

    /**
     * New reflected snapshot.
     *
     * @param types Classes to inspect
     */
    // @checkstyle ConstructorsCodeFreeCheck (3 lines)
    public ReflectedArchitectureSnapshot(final List<Class<?>> types) {
        this.types = List.copyOf(types);
        this.line = "%s -> %s";
    }

    @Override
    public ArchitectureSnapshot value() {
        final Set<String> classes = this.classes();
        final Set<String> interfaces = this.interfaces();
        final Set<String> eligible = new TreeSet<>();
        eligible.addAll(classes);
        eligible.addAll(interfaces);
        final Set<String> rels = new TreeSet<>();
        final Set<String> dependencies = new TreeSet<>();
        for (final Class<?> item : this.types) {
            this.addRelations(item, eligible, rels);
            this.addDependencies(item, eligible, dependencies);
        }
        return new ArchitectureSnapshot(
            classes,
            interfaces,
            rels,
            dependencies
        );
    }

    Set<String> classes() {
        final Set<String> classes = new TreeSet<>();
        for (final Class<?> item : this.types) {
            if (!item.isInterface()) {
                classes.add(item.getName());
            }
        }
        return classes;
    }

    Set<String> interfaces() {
        final Set<String> interfaces = new TreeSet<>();
        for (final Class<?> item : this.types) {
            if (item.isInterface()) {
                interfaces.add(item.getName());
            }
        }
        return interfaces;
    }

    void addRelations(
        final Class<?> item,
        final Set<String> eligible,
        final Set<String> rels
    ) {
        final String source = item.getName();
        final Class<?> parent = item.getSuperclass();
        if (parent != null && !Object.class.equals(parent)) {
            this.addLine(source, parent.getName(), eligible, rels);
        }
        for (final Class<?> contract : item.getInterfaces()) {
            this.addLine(source, contract.getName(), eligible, rels);
        }
    }

    void addDependencies(
        final Class<?> item,
        final Set<String> eligible,
        final Set<String> dependencies
    ) {
        final String source = item.getName();
        for (final Field field : item.getDeclaredFields()) {
            this.addDependency(source, field.getType(), eligible, dependencies);
        }
        for (final Method method : item.getDeclaredMethods()) {
            if (!method.isSynthetic()) {
                this.addDependency(
                    source,
                    method.getReturnType(),
                    eligible,
                    dependencies
                );
                for (final Class<?> parameter : method.getParameterTypes()) {
                    this.addDependency(source, parameter, eligible, dependencies);
                }
            }
        }
        for (final Constructor<?> constructor : item.getDeclaredConstructors()) {
            if (!constructor.isSynthetic()) {
                for (final Class<?> parameter : constructor.getParameterTypes()) {
                    this.addDependency(source, parameter, eligible, dependencies);
                }
            }
        }
    }

    // @checkstyle ParameterNumberCheck (20 lines)
    void addDependency(
        final String source,
        final Class<?> rawtarget,
        final Set<String> eligible,
        final Set<String> dependencies
    ) {
        Class<?> target = rawtarget;
        while (target.isArray()) {
            target = target.getComponentType();
        }
        if (!target.isPrimitive()) {
            this.addLine(source, target.getName(), eligible, dependencies);
        }
    }

    // @checkstyle ParameterNumberCheck (20 lines)
    void addLine(
        final String source,
        final String target,
        final Set<String> eligible,
        final Set<String> lines
    ) {
        if (eligible.contains(target) && !source.equals(target)) {
            lines.add(String.format(this.line, source, target));
        }
    }
}
