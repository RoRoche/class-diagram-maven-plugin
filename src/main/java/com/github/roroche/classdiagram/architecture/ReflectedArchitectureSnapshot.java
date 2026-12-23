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
 * @since 0.0.6
 */
public final class ReflectedArchitectureSnapshot implements Scalar<ArchitectureSnapshot> {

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
    }

    // @checkstyle CyclomaticComplexityCheck (500 lines)
    // @checkstyle ExecutableStatementCountCheck (500 lines)
    // @checkstyle JavaNCSSCheck (500 lines)
    // @checkstyle NPathComplexityCheck (500 lines)
    // @checkstyle NestedIfDepthCheck (500 lines)
    // @checkstyle NestedForDepthCheck (500 lines)
    @Override
    @SuppressWarnings({
        "PMD.CognitiveComplexity",
        "PMD.NPathComplexity",
        "PMD.AvoidDeeplyNestedIfStmts",
        "PMD.NcssCount"
    })
    public ArchitectureSnapshot value() {
        final Set<String> classes = new TreeSet<>();
        final Set<String> interfaces = new TreeSet<>();
        for (final Class<?> item : this.types) {
            if (item.isInterface()) {
                interfaces.add(item.getName());
            } else {
                classes.add(item.getName());
            }
        }
        final Set<String> eligible = new TreeSet<>();
        eligible.addAll(classes);
        eligible.addAll(interfaces);
        final Set<String> rels = new TreeSet<>();
        final Set<String> dependencies = new TreeSet<>();
        for (final Class<?> item : this.types) {
            final String source = item.getName();
            final Class<?> parent = item.getSuperclass();
            if (parent != null && !Object.class.equals(parent)) {
                final String target = parent.getName();
                if (eligible.contains(target) && !source.equals(target)) {
                    rels.add(String.format("%s -> %s", source, target));
                }
            }
            for (final Class<?> contract : item.getInterfaces()) {
                final String target = contract.getName();
                if (eligible.contains(target) && !source.equals(target)) {
                    rels.add(String.format("%s -> %s", source, target));
                }
            }
            for (final Field field : item.getDeclaredFields()) {
                Class<?> target = field.getType();
                while (target.isArray()) {
                    target = target.getComponentType();
                }
                if (!target.isPrimitive()) {
                    final String name = target.getName();
                    if (eligible.contains(name) && !source.equals(name)) {
                        dependencies.add(String.format("%s -> %s", source, name));
                    }
                }
            }
            for (final Method method : item.getDeclaredMethods()) {
                if (!method.isSynthetic()) {
                    Class<?> target = method.getReturnType();
                    while (target.isArray()) {
                        target = target.getComponentType();
                    }
                    if (!target.isPrimitive()) {
                        final String name = target.getName();
                        if (eligible.contains(name) && !source.equals(name)) {
                            dependencies.add(String.format("%s -> %s", source, name));
                        }
                    }
                    for (final Class<?> parameter : method.getParameterTypes()) {
                        target = parameter;
                        while (target.isArray()) {
                            target = target.getComponentType();
                        }
                        if (!target.isPrimitive()) {
                            final String name = target.getName();
                            if (eligible.contains(name) && !source.equals(name)) {
                                dependencies.add(String.format("%s -> %s", source, name));
                            }
                        }
                    }
                }
            }
            for (final Constructor<?> constructor : item.getDeclaredConstructors()) {
                if (!constructor.isSynthetic()) {
                    for (final Class<?> parameter : constructor.getParameterTypes()) {
                        Class<?> target = parameter;
                        while (target.isArray()) {
                            target = target.getComponentType();
                        }
                        if (!target.isPrimitive()) {
                            final String name = target.getName();
                            if (eligible.contains(name) && !source.equals(name)) {
                                dependencies.add(String.format("%s -> %s", source, name));
                            }
                        }
                    }
                }
            }
        }
        return new ArchitectureSnapshot(
            classes,
            interfaces,
            rels,
            dependencies
        );
    }
}
