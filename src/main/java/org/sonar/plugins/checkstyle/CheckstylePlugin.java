////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 3 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
////////////////////////////////////////////////////////////////////////////////

package org.sonar.plugins.checkstyle;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import javax.annotation.Nullable;

import org.sonar.api.Plugin;
import org.sonar.api.PropertyType;
import org.sonar.api.config.PropertyDefinition;
import org.sonar.api.resources.Qualifiers;

/**
 * SonarQube plugin entry point registering Checkstyle extensions and properties.
 */
public final class CheckstylePlugin implements Plugin {

    /** Property category name for Checkstyle settings. */
    private static final String CHECKSTYLE_CATEGORY_NAME = "java";
    /** Property subcategory name for Checkstyle settings. */
    private static final String CHECKSTYLE_SUB_CATEGORY_NAME = "Checkstyle";

    /** Description text for Checker-level filters property. */
    private static final String CHECKER_FILTERS_DESCRIPTION =
            readDescription("checker-filters-description.html");

    /** Description text for TreeWalker-level filters property. */
    private static final String TREEWALKER_FILTERS_DESCRIPTION =
            readDescription("treewalker-filters-description.html");

    /** Description text for Checker tab width property. */
    private static final String CHECKER_TAB_WIDTH_DESCRIPTION =
            readDescription("checker-tab-width-description.html");

    /**
     * Reads a plugin description text block from a classpath resource.
     *
     * @param resourcePath the classpath resource path
     * @return the trimmed UTF-8 resource contents
     */
    static String readDescription(final String resourcePath) {
        return readDescription(
                CheckstylePlugin.class.getResourceAsStream(resourcePath), resourcePath);
    }

    /**
     * Reads a plugin description text block from the given stream.
     *
     * @param stream the classpath resource stream, or {@code null} if missing
     * @param resourcePath the resource path for diagnostics
     * @return the trimmed UTF-8 contents
     * @throws IllegalStateException if the resource stream is {@code null} or cannot be read
     */
    static String readDescription(
            @Nullable final InputStream stream, final String resourcePath) {
        if (stream == null) {
            throw new IllegalStateException("Resource not found: " + resourcePath);
        }
        try (InputStream resourceStream = stream) {
            return new String(resourceStream.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
        catch (IOException exception) {
            throw new IllegalStateException("Failed to read resource: " + resourcePath,
                    exception);
        }
    }

    /**
     * Returns all SonarQube extension classes and property definitions provided by this plugin.
     *
     * @return list of plugin extensions.
     */
    @SuppressWarnings("rawtypes")
    public static List getExtensions() {
        return Arrays
                .asList(PropertyDefinition.builder(CheckstyleConstants.CHECKER_FILTERS_KEY)
                                .defaultValue(CheckstyleConstants.CHECKER_FILTERS_DEFAULT_VALUE)
                                .category(CHECKSTYLE_CATEGORY_NAME)
                                .subCategory(CHECKSTYLE_SUB_CATEGORY_NAME)
                                .name("Checker Filters")
                                .description(CHECKER_FILTERS_DESCRIPTION)
                                .type(PropertyType.TEXT)
                                .onQualifiers(Qualifiers.PROJECT).build(),
                        PropertyDefinition.builder(CheckstyleConstants.TREEWALKER_FILTERS_KEY)
                                .defaultValue(CheckstyleConstants.TREEWALKER_FILTERS_DEFAULT_VALUE)
                                .category(CHECKSTYLE_CATEGORY_NAME)
                                .subCategory(CHECKSTYLE_SUB_CATEGORY_NAME)
                                .name("Treewalker Filters")
                                .description(TREEWALKER_FILTERS_DESCRIPTION)
                                .type(PropertyType.TEXT)
                                .onQualifiers(Qualifiers.PROJECT).build(),
                        PropertyDefinition.builder(CheckstyleConstants.CHECKER_TAB_WIDTH)
                                .category(CHECKSTYLE_CATEGORY_NAME)
                                .subCategory(CHECKSTYLE_SUB_CATEGORY_NAME)
                                .name("Tab Width")
                                .description(CHECKER_TAB_WIDTH_DESCRIPTION)
                                .type(PropertyType.INTEGER)
                                .onQualifiers(Qualifiers.PROJECT)
                                .build(),
                        PropertyDefinition.builder(CheckstyleConfiguration.PROPERTY_GENERATE_XML)
                                .defaultValue("false").category(CHECKSTYLE_CATEGORY_NAME)
                                .subCategory(CHECKSTYLE_SUB_CATEGORY_NAME)
                                .name("Generate XML Report").type(PropertyType.BOOLEAN).hidden()
                                .build(),

                        CheckstyleSensor.class, CheckstyleConfiguration.class,
                        CheckstyleExecutor.class, CheckstyleAuditListener.class,
                        CheckstyleRulesDefinition.class);
    }

    @Override
    public void define(final Context context) {
        context.addExtensions(getExtensions());
    }

}
