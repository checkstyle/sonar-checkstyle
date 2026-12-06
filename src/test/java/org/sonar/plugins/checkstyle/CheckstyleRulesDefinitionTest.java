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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.sonar.api.server.rule.RulesDefinition;
import org.sonar.plugins.checkstyle.metadata.CheckstyleMetadata;

class CheckstyleRulesDefinitionTest {

    private static final Pattern CODE_OR_PRE_BLOCK =
            Pattern.compile("<(code|pre)[^>]*>.*?</\\1>", Pattern.DOTALL);

    @Test
    void test() {
        final CheckstyleRulesDefinition definition = new CheckstyleRulesDefinition();
        final RulesDefinition.Context context = new RulesDefinition.Context();
        definition.define(context);
        final RulesDefinition.Repository repository = context
                .repository(CheckstyleConstants.REPOSITORY_KEY);

        assertThat(repository.name()).isEqualTo(CheckstyleConstants.REPOSITORY_NAME);
        assertThat(repository.language()).isEqualTo("java");

        final List<RulesDefinition.Rule> rules = repository.rules();
        final Map<String, Integer> ruleCounts = new HashMap<>();
        rules.forEach(rule -> {
            final String name = rule.key().replace("template", "");
            ruleCounts.merge(name, 1, Integer::sum);
        });
        final List<String> duplicatedRuleWithTemplate = ruleCounts.entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Entry::getKey)
                .toList();
        final List<String> rulesWithDuplicateTemplate = ruleCounts.entrySet().stream()
                .filter(entry -> entry.getValue() == 1)
                .map(Entry::getKey)
                .toList();
        // such number should not change during checkstyle version upgrade
        assertThat(duplicatedRuleWithTemplate).isEmpty();
        // all new Rules should fall in this group
        assertThat(rulesWithDuplicateTemplate).hasSize(234);

        for (RulesDefinition.Rule rule : rules) {
            assertThat(rule.key()).isNotNull();
            assertThat(rule.internalKey()).isNotNull();
            assertThat(rule.name()).isNotNull();
            assertThat(rule.htmlDescription()).isNotNull();
            final String descriptionOutsideCode =
                    CODE_OR_PRE_BLOCK.matcher(rule.htmlDescription()).replaceAll("");
            assertThat(descriptionOutsideCode)
                    .overridingErrorMessage("Module '%s' contains raw javadoc tag", rule.key())
                    .doesNotContain("{@");
            assertThat(rule.severity()).isNotNull();
            assertThat(rule.debtRemediationFunction()).isNull();

            for (RulesDefinition.Param param : rule.params()) {
                assertThat(param.name()).isNotNull();
                assertThat(param.description()).overridingErrorMessage(
                        "Description is not set for parameter '" + param.name() + "' of rule '"
                                + rule.key()).isNotNull();
                assertThat(param.description())
                        .overridingErrorMessage(
                                "Parameter '%s' of rule '%s' contains markup or entities: %s",
                                param.name(), rule.key(), param.description())
                        .doesNotContain("{@", "<code>", "</code>", "<a ", "</a>", "<b>", "</b>",
                                "<em>", "</em>", "&lt;", "&gt;", "&amp;", "&#", "\n", "\r");
            }
        }
    }

    @Test
    void testSanitizePropertyDescription() {
        assertThat(CheckstyleMetadata.sanitizePropertyDescription(null)).isNull();
        assertThat(CheckstyleMetadata.sanitizePropertyDescription(
                "Ignore {@code @Override}, {@link String}, and {@literal <T>}."))
                .isEqualTo("Ignore @Override, String, and <T>.");
        assertThat(CheckstyleMetadata.sanitizePropertyDescription(
                "Ignore <a href=\"https://example.org\">\n unnamed</a>, <b>flag</b>,"
                        + " <em>file</em>, and &lt;p&gt; (&#47;* c *&#47;)."))
                .isEqualTo("Ignore unnamed, flag, file, and <p> (/* c */).");

        final CheckstyleRulesDefinition definition = new CheckstyleRulesDefinition();
        final RulesDefinition.Context context = new RulesDefinition.Context();
        definition.define(context);
        final RulesDefinition.Repository repository = context
                .repository(CheckstyleConstants.REPOSITORY_KEY);

        final RulesDefinition.Rule javadocParagraph = repository.rule(
                "com.puppycrawl.tools.checkstyle.checks.javadoc."
                        + "JavadocParagraphChecktemplate");
        assertThat(javadocParagraph.param("allowNewlineParagraph").description()).isEqualTo(
                "Control whether the <p> tag should be placed immediately before the first word.");

        final RulesDefinition.Rule trailingComment = repository.rule(
                "com.puppycrawl.tools.checkstyle.checks.TrailingCommentChecktemplate");
        assertThat(trailingComment.param("format").description())
                .doesNotContain("<code>", "</code>");
        assertThat(trailingComment.param("legalComment").description())
                .doesNotContain("<code>", "</code>");

        final RulesDefinition.Rule finalLocalVariable = repository.rule(
                "com.puppycrawl.tools.checkstyle.checks.coding."
                        + "FinalLocalVariableChecktemplate");
        assertThat(finalLocalVariable.param("validateEnhancedForLoopVariable").description())
                .isEqualTo("Control whether to check enhanced for-loop variable.");

        final RulesDefinition.Rule parameterNumber = repository.rule(
                "com.puppycrawl.tools.checkstyle.checks.sizes."
                        + "ParameterNumberChecktemplate");
        assertThat(parameterNumber.param("ignoreOverriddenMethods").description())
                .isEqualTo("Ignore number of parameters for methods with @Override annotation.");
    }

}
