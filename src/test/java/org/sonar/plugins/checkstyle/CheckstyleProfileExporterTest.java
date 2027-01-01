////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code for adherence to a set of rules.
// Copyright (C) 2001-2027 the original author or authors.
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
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

import javax.annotation.CheckForNull;
import javax.annotation.Nullable;

import org.apache.commons.lang3.StringUtils;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.sonar.api.batch.rule.ActiveRule;
import org.sonar.api.batch.rule.ActiveRules;
import org.sonar.api.batch.rule.internal.DefaultActiveRules;
import org.sonar.api.config.Configuration;
import org.sonar.api.config.PropertyDefinitions;
import org.sonar.api.config.internal.ConfigurationBridge;
import org.sonar.api.config.internal.MapSettings;
import org.sonar.api.rule.RuleKey;
import org.sonar.api.utils.System2;

import com.puppycrawl.tools.checkstyle.ConfigurationLoader;
import com.puppycrawl.tools.checkstyle.PropertiesExpander;

class CheckstyleProfileExporterTest {

    private final ActiveRule testActiveRule = new StubActiveRule(
                    RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                    "com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocPackageCheck"),
                    "Checker/JavadocPackage", "TEMPLATE", "abcde");

    private Configuration settings;

    @BeforeEach
    void prepare() {
        initSettings(null, null);
        System.setProperty("javax.xml.transform.TransformerFactory",
                "com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
    }

    @AfterEach
    void tearDown() {
        System.setProperty("javax.xml.transform.TransformerFactory", "");
    }

    @Test
    void noCheckstyleActiveRulesToExport() {
        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(Collections.emptyList());

        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);

        CheckstyleTestUtils.assertSimilarXmlWithResource(
                "/org/sonar/plugins/checkstyle/CheckstyleProfileExporterTest/"
                        + "noCheckstyleActiveRulesToExport.xml",
                sanitizeForTests(writer.toString()));
    }

    @Test
    void singleCheckstyleActiveRulesToExport() {
        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(Collections.singletonList(testActiveRule));

        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);

        CheckstyleTestUtils.assertSimilarXmlWithResource(
                "/org/sonar/plugins/checkstyle/CheckstyleProfileExporterTest/"
                        + "singleCheckstyleActiveRulesToExport.xml",
                sanitizeForTests(writer.toString()));
    }

    @Test
    void treewalkerCheckstyleActiveRulesToExport() {
        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(Collections.singletonList(new StubActiveRule(
                    RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                    "com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocPackageCheck"),
                    "Checker/TreeWalker/JavadocPackage", "TEMPLATE", null)));

        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);

        CheckstyleTestUtils.assertSimilarXmlWithResource(
                "/org/sonar/plugins/checkstyle/CheckstyleProfileExporterTest/"
                        + "treewalkerCheckstyleActiveRulesToExport.xml",
                sanitizeForTests(writer.toString()));
    }

    @Test
    void sameCheckstyleActiveRulesToExport() {
        final List<ActiveRule> rules = new ArrayList<>();
        rules.add(testActiveRule);
        rules.add(new StubActiveRule(RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                    "com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocPackageCheck"),
                    "Checker/JavadocPackage", "TEMPLATE", "fghij"));
        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(rules);

        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);

        CheckstyleTestUtils.assertSimilarXmlWithResource(
                "/org/sonar/plugins/checkstyle/CheckstyleProfileExporterTest/"
                        + "sameCheckstyleActiveRulesToExport.xml",
                sanitizeForTests(writer.toString()));
    }

    @Test
    void noCheckstyleTemplateActiveRulesToExport() {
        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(Collections.singletonList(new StubActiveRule(
                    RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                    "com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocPackageCheck"),
                    "Checker/JavadocPackage", null, "fghij")));

        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);

        CheckstyleTestUtils.assertSimilarXmlWithResource(
                "/org/sonar/plugins/checkstyle/CheckstyleProfileExporterTest/"
                        + "noCheckstyleTemplateActiveRulesToExport.xml",
                sanitizeForTests(writer.toString()));
    }

    @Test
    void blankParamCheckstyleActiveRulesToExport() {
        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(Collections.singletonList(new StubActiveRule(
                    RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                    "com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocPackageCheck"),
                    "Checker/JavadocPackage", "TEMPLATE", "")));

        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);

        CheckstyleTestUtils.assertSimilarXmlWithResource(
                "/org/sonar/plugins/checkstyle/CheckstyleProfileExporterTest/"
                        + "blankParamCheckstyleActiveRulesToExport.xml",
                sanitizeForTests(writer.toString()));
    }

    @Test
    void unsetFilterPropertiesAreOmitted() {
        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(new MapSettings().asConfig())
                .exportProfile(new DefaultActiveRules(Collections.emptyList()), writer);

        Assertions.assertThat(writer.toString())
                .isEqualTo(
                        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                                + CheckstyleProfileExporter.DOCTYPE_DECLARATION
                                + "<!-- Generated by Sonar -->"
                                + "<module name=\"Checker\">"
                                + "<module name=\"TreeWalker\"></module>"
                                + "</module>")
                .doesNotContain("null");
    }

    @Test
    void activeRulesThrowsException() throws IOException {
        final CheckstyleProfileExporter exporter = new CheckstyleProfileExporter(settings);
        final ActiveRules activeRules = new DefaultActiveRules(Collections.emptyList());
        try (Writer writer = new IoExceptionWriter()) {
            final IllegalStateException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    IllegalStateException.class,
                    () -> exporter.exportProfile(activeRules, writer));
            Assertions.assertThat(exception.getMessage()).isEqualTo("Fail to export active rules.");
        }
    }

    @Test
    void addCustomCheckerFilters() {
        initSettings(CheckstyleConstants.CHECKER_FILTERS_KEY,
                "<module name=\"SuppressionCommentFilter\">"
                        + "<property name=\"offCommentFormat\" value=\"BEGIN GENERATED CODE\"/>"
                        + "<property name=\"onCommentFormat\" value=\"END GENERATED CODE\"/>"
                        + "</module>" + "<module name=\"SuppressWithNearbyCommentFilter\">"
                        + "<property name=\"commentFormat\""
                        + " value=\"CHECKSTYLE IGNORE (\\w+) FOR NEXT (\\d+) LINES\"/>"
                        + "<property name=\"checkFormat\" value=\"$1\"/>"
                        + "<property name=\"messageFormat\" value=\"$2\"/>" + "</module>");

        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(Collections.singletonList(testActiveRule));
        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);

        CheckstyleTestUtils.assertSimilarXmlWithResource(
                "/org/sonar/plugins/checkstyle/CheckstyleProfileExporterTest/"
                        + "addCustomFilters.xml", sanitizeForTests(writer.toString()));
    }

    @Test
    void addCustomTreewalkerFilters() {
        initSettings(CheckstyleConstants.TREEWALKER_FILTERS_KEY,
                "<module name=\"SuppressWithNearbyCommentFilter\"/>");

        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(Collections.singletonList(testActiveRule));
        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);

        CheckstyleTestUtils.assertSimilarXmlWithResource(
                "/org/sonar/plugins/checkstyle/CheckstyleProfileExporterTest/"
                        + "addCustomTreewalkerFilters.xml", sanitizeForTests(writer.toString()));
    }

    @Test
    void suppressWarningsHolderAddedForActiveFilterVariants() {
        final List<String> activeFilterConfigs = List.of(
                "<module name=\"SuppressWarningsFilter\"/>",
                "<module name=\"com.puppycrawl.tools.checkstyle.filters."
                        + "SuppressWarningsFilter\"/>",
                "<module\n  name = 'SuppressWarningsFilter'\n/>",
                "<module name=\"SuppressWarningsFilter\">"
                        + "<property name=\"id\" value=\"swf\"/></module>",
                """
                <!-- leading comment -->
                <module name="BeforeExecutionExclusionFileFilter"/>
                <module name='SuppressWarningsFilter' />
                """);

        for (String filtersXml : activeFilterConfigs) {
            initSettings(CheckstyleConstants.CHECKER_FILTERS_KEY, filtersXml);

            final StringWriter writer = new StringWriter();
            new CheckstyleProfileExporter(settings)
                    .exportProfile(new DefaultActiveRules(Collections.emptyList()), writer);

            Assertions.assertThat(writer.toString())
                    .as("Expected SuppressWarningsHolder for filter XML: %s", filtersXml)
                    .contains("<module name=\"SuppressWarningsHolder\"/>");
        }
    }

    @Test
    void suppressWarningsHolderOmittedWhenFilterInactiveOrInvalid() {
        final List<String> inactiveFilterConfigs = List.of(
                "",
                "   \n\t  ",
                "<!-- <module name=\"SuppressWarningsFilter\" /> -->",
                "<module name=\"SuppressWarningsFilterExtra\"/>",
                "<module name=\"OtherFilter\">"
                        + "<module name=\"SuppressWarningsFilter\"/></module>",
                "<!DOCTYPE foo SYSTEM \"file:///etc/passwd\">"
                        + "<module name=\"SuppressWarningsFilter\"/>",
                "<module name=\"SuppressWarningsFilter\"");

        for (String filtersXml : inactiveFilterConfigs) {
            initSettings(CheckstyleConstants.CHECKER_FILTERS_KEY, filtersXml);

            final StringWriter writer = new StringWriter();
            new CheckstyleProfileExporter(settings)
                    .exportProfile(new DefaultActiveRules(Collections.emptyList()), writer);

            Assertions.assertThat(writer.toString())
                    .as("Expected no SuppressWarningsHolder for filter XML: %s", filtersXml)
                    .doesNotContain("<module name=\"SuppressWarningsHolder\"/>");
        }
    }

    @Test
    void preservesTabAndNewlineCharactersInPropertyValues(@TempDir Path tempDir)
            throws Exception {
        final ActiveRule headerRule = new StubActiveRule(
                RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                        "com.puppycrawl.tools.checkstyle.checks.header.HeaderCheck"),
                "Checker/Header", "TEMPLATE", "header", "// Line 1\r\n// Line 2");
        final ActiveRule regexpRule = new StubActiveRule(
                RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                        "com.puppycrawl.tools.checkstyle.checks.regexp.RegexpSinglelineCheck"),
                "Checker/RegexpSingleline", "TEMPLATE", "format", "foo\tbar");
        final ActiveRule multilineRule = new StubActiveRule(
                RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                        "com.puppycrawl.tools.checkstyle.checks.regexp.RegexpMultilineCheck"),
                "Checker/RegexpMultiline", "TEMPLATE", "format", "alpha\nbeta");
        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(List.of(headerRule, regexpRule, multilineRule));

        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);
        final String xml = writer.toString();
        Assertions.assertThat(xml)
                .contains("value=\"// Line 1&#13;&#10;// Line 2\"")
                .contains("value=\"foo&#9;bar\"")
                .contains("value=\"alpha&#10;beta\"");

        final Path xmlFile = tempDir.resolve("checkstyle.xml");
        Files.writeString(xmlFile, xml, StandardCharsets.UTF_8);
        final com.puppycrawl.tools.checkstyle.api.Configuration loaded =
                ConfigurationLoader.loadConfiguration(xmlFile.toString(),
                        new PropertiesExpander(new Properties()));
        final Map<String, String> loadedProps = new HashMap<>();
        for (com.puppycrawl.tools.checkstyle.api.Configuration child : loaded.getChildren()) {
            if (child.getPropertyNames().length > 0) {
                if ("Header".equals(child.getName())) {
                    loadedProps.put("Header", child.getProperty("header"));
                }
                else if ("RegexpSingleline".equals(child.getName())) {
                    loadedProps.put("RegexpSingleline", child.getProperty("format"));
                }
                else if ("RegexpMultiline".equals(child.getName())) {
                    loadedProps.put("RegexpMultiline", child.getProperty("format"));
                }
            }
        }
        Assertions.assertThat(loadedProps)
                .containsEntry("Header", "// Line 1\r\n// Line 2")
                .containsEntry("RegexpSingleline", "foo\tbar")
                .containsEntry("RegexpMultiline", "alpha\nbeta");
    }

    @Test
    void preservesDollarSignsInPropertyValues(@TempDir Path tempDir)
            throws Exception {
        final ActiveRule regexpRule = new StubActiveRule(
                RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                        "com.puppycrawl.tools.checkstyle.checks.regexp.RegexpSinglelineCheck"),
                "Checker/RegexpSingleline", "TEMPLATE", "format", "\\$\\{name\\}");
        final ActiveRule headerRule = new StubActiveRule(
                RuleKey.of(CheckstyleConstants.REPOSITORY_KEY,
                        "com.puppycrawl.tools.checkstyle.checks.header.HeaderCheck"),
                "Checker/Header", "TEMPLATE", "header", "// price $$ and ${version}");
        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(List.of(regexpRule, headerRule));

        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);
        final String xml = writer.toString();
        Assertions.assertThat(xml)
                .contains("value=\"\\$$\\{name\\}\"")
                .contains("value=\"// price $$$$ and $${version}\"");

        final Path xmlFile = tempDir.resolve("checkstyle.xml");
        Files.writeString(xmlFile, xml, StandardCharsets.UTF_8);
        final com.puppycrawl.tools.checkstyle.api.Configuration loaded =
                ConfigurationLoader.loadConfiguration(xmlFile.toString(),
                        new PropertiesExpander(new Properties()));
        final Map<String, String> loadedProps = new HashMap<>();
        for (com.puppycrawl.tools.checkstyle.api.Configuration child : loaded.getChildren()) {
            if ("RegexpSingleline".equals(child.getName())) {
                loadedProps.put("RegexpSingleline", child.getProperty("format"));
            }
            else if ("Header".equals(child.getName())) {
                loadedProps.put("Header", child.getProperty("header"));
            }
        }
        Assertions.assertThat(loadedProps)
                .containsEntry("RegexpSingleline", "\\$\\{name\\}")
                .containsEntry("Header", "// price $$ and ${version}");
    }

    @Test
    void addTabWidthProperty() {
        initSettings(CheckstyleConstants.CHECKER_TAB_WIDTH, "8");

        final ActiveRules activeRules = Mockito.mock(ActiveRules.class);
        Mockito.when(activeRules.findByRepository(CheckstyleConstants.REPOSITORY_KEY))
                .thenReturn(Collections.singletonList(testActiveRule));
        final StringWriter writer = new StringWriter();
        new CheckstyleProfileExporter(settings).exportProfile(activeRules, writer);

        CheckstyleTestUtils.assertSimilarXmlWithResource(
                "/org/sonar/plugins/checkstyle/CheckstyleProfileExporterTest/"
                        + "addTabWidthProperty.xml", sanitizeForTests(writer.toString()));
    }

    @SuppressWarnings("unchecked")
    private void initSettings(@Nullable String key, @Nullable String property) {
        final MapSettings mapSettings = new MapSettings(
                new PropertyDefinitions(System2.INSTANCE, CheckstylePlugin.getExtensions()));
        if (Objects.nonNull(key)) {
            mapSettings.setProperty(key, property);
        }
        settings = new ConfigurationBridge(mapSettings);
    }

    private static String sanitizeForTests(String xml) {
        // remove the doctype declaration, else the unit test fails when
        // executed offline
        return StringUtils.remove(xml, CheckstyleProfileExporter.DOCTYPE_DECLARATION);
    }

    private static final class IoExceptionWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("test exception handling");
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("test exception handling");
        }

        @Override
        public void close() {
            // nothing to close
        }
    }

    /**
     * Creation of {@link ActiveRule} for testing purposes.
     */
    private static final class StubActiveRule implements ActiveRule {
        private final RuleKey activeRuleKey;
        private final String ruleInternalKey;
        private final String templateActiveRuleKey;
        private final Map<String, String> parameters = new HashMap<>();

        StubActiveRule(RuleKey activeRuleKey,
                       String ruleInternalKey,
                       String templateActiveRuleKey,
                       String paramValue) {
            this(activeRuleKey, ruleInternalKey, templateActiveRuleKey, "format", paramValue);
        }

        StubActiveRule(RuleKey activeRuleKey,
                       String ruleInternalKey,
                       String templateActiveRuleKey,
                       String paramKey,
                       String paramValue) {
            this.activeRuleKey = activeRuleKey;
            this.ruleInternalKey = ruleInternalKey;
            this.templateActiveRuleKey = templateActiveRuleKey;
            parameters.put(paramKey, paramValue);
        }

        @Override
        public RuleKey ruleKey() {
            return activeRuleKey;
        }

        @Override
        public String severity() {
            return "MAJOR";
        }

        @Override
        public String language() {
            return null;
        }

        @CheckForNull
        @Override
        public String param(String paramKey) {
            return null;
        }

        @CheckForNull
        @Override
        public String qpKey() {
            return null;
        }

        @Override
        public Map<String, String> params() {
            return Collections.unmodifiableMap(parameters);
        }

        @CheckForNull
        @Override
        public String internalKey() {
            return ruleInternalKey;
        }

        @CheckForNull
        @Override
        public String templateRuleKey() {
            return templateActiveRuleKey;
        }
    }

}
