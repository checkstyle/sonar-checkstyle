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

package org.sonar.plugins.checkstyle.metadata;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.Nullable;

import org.apache.commons.text.StringEscapeUtils;
import org.sonar.api.rule.RuleStatus;
import org.sonar.api.server.rule.RuleParamType;
import org.sonar.api.server.rule.RulesDefinition;
import org.sonar.plugins.checkstyle.metadata.SonarRulePropertyLoader.AdditionalRuleProperties;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableMap;
import com.puppycrawl.tools.checkstyle.meta.ModuleDetails;
import com.puppycrawl.tools.checkstyle.meta.ModulePropertyDetails;
import com.puppycrawl.tools.checkstyle.meta.ModuleType;
import com.puppycrawl.tools.checkstyle.meta.XmlMetaReader;

/**
 * Builds SonarQube rule and parameter metadata from Checkstyle XML descriptors.
 */
public class CheckstyleMetadata {

    /** Custom display names for Checkstyle modules with non-standard capitalization. */
    private static final Map<String, String> MODULE_NAME_EXCEPTIONS = ImmutableMap.of(
            "JavaNCSS", "Java NCSS",
            "NPathComplexity", "NPath Complexity"
    );

    /** Suffix identifying Checkstyle option enum types. */
    private static final String OPTION_STRING = "Option";
    /** Comma separator used when serializing token lists. */
    private static final String COMMA_STRING = ",";
    /** Maximum SonarQube database column length for parameter option metadata. */
    private static final int PARAM_TYPE_DB_COLUMN_TYPE_SIZE_LIMIT = 512;
    /** Pattern matching inline Javadoc tags and HTML tags in property descriptions. */
    private static final Pattern DESCRIPTION_MARKUP_PATTERN = Pattern.compile(
            "\\{@(?:code|literal|linkplain|link|value)\\s++([^}]*)}|<[^>]+>");
    /** Pattern matching runs of whitespace including non-breaking spaces. */
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("[\\s\\u00a0]+");

    /** SonarQube rule repository builder. */
    private final RulesDefinition.NewRepository repository;
    /** Loaded Checkstyle module metadata indexed by fully qualified class name. */
    private final Map<String, ModuleDetails> metadataRepo;

    /**
     * Creates a metadata builder backed by all discovered Checkstyle modules.
     *
     * @param repository SonarQube rule repository builder.
     */
    public CheckstyleMetadata(RulesDefinition.NewRepository repository) {
        this.repository = repository;
        metadataRepo = new HashMap<>();
        XmlMetaReader.readAllModulesIncludingThirdPartyIfAny()
                .forEach(moduleDetails -> { // NOSONAR
                    metadataRepo.put(moduleDetails.getFullQualifiedName(),
                            moduleDetails);
                });
    }

    /**
     * Create checkstyle metadata for checks.
     */
    public void createRulesWithMetadata() {

        final Map<String, SonarRulePropertyLoader.AdditionalRuleProperties> additionalRuleData =
                getAdditionalDetails("rules-meta.yml");

        metadataRepo.entrySet().stream()
                .filter(entry -> entry.getValue().getModuleType() == ModuleType.CHECK)
                .forEach(check -> forEachCheck(check, additionalRuleData));
    }

    /**
     * Processing to do when examining each check found.
     *
     * @param check The check to do processing on.
     * @param additionalRuleData The additional rule data to save.
     */
    private void forEachCheck(Map.Entry<String, ModuleDetails> check,
            Map<String, AdditionalRuleProperties> additionalRuleData) {
        final ModuleDetails moduleDetails = check.getValue();
        final boolean isTemplate = !moduleDetails.getProperties().isEmpty();
        final String fullCheckName = getFullCheckName(moduleDetails.getName());
        final String fullQualifiedName = moduleDetails.getFullQualifiedName();
        final RulesDefinition.NewRule rule;
        if (isTemplate) {
            rule = repository
                    .createRule(fullQualifiedName + "template")
                    .setName(fullCheckName + " Template");
        }
        else {
            rule = repository
                    .createRule(fullQualifiedName)
                    .setName(fullCheckName);
        }
        rule.setHtmlDescription(moduleDetails.getDescription())
                .setInternalKey(getInternalKey(moduleDetails))
                .setSeverity("MINOR")
                .setStatus(RuleStatus.READY);
        final String tag = getRuleTag(moduleDetails.getFullQualifiedName(),
                additionalRuleData.get(check.getKey()));
        if (tag != null) {
            rule.setTags(tag);
        }
        if (isTemplate) {
            rule.setTemplate(true);
        }

        for (ModulePropertyDetails property : moduleDetails.getProperties()) {
            constructParams(moduleDetails.getName(),
                    rule.createParam(property.getName()),
                    property);
        }
    }

    /**
     * Get enum values for the provided enum class name.
     *
     * @param enumName enum class name
     * @return enum values
     * @throws IllegalStateException if the enum class cannot be found.
     */
    private List<String> getEnumValues(String enumName) {
        final Class<?> loadedClass;
        try {
            loadedClass = Class.forName(enumName, true, getClass().getClassLoader());
        }
        catch (ClassNotFoundException exception) {
            throw new IllegalStateException("exception occured during getClass for " + enumName,
                    exception);
        }
        final Object[] vals = loadedClass.getEnumConstants();
        final List<String> enumVals = new ArrayList<>();
        for (Object val : vals) {
            enumVals.add(val.toString());
            enumVals.add(val.toString().toLowerCase(Locale.ENGLISH));
        }
        return enumVals;
    }

    /**
     * Construct check parameter metadata.
     *
     * @param checkName check name
     * @param param parameter details fetched from sonar database
     * @param modulePropertyDetails constructed new parameter metadata
     */
    private void constructParams(String checkName, RulesDefinition.NewParam param,
                                        ModulePropertyDetails modulePropertyDetails) {
        param.setDescription(sanitizePropertyDescription(modulePropertyDetails.getDescription()))
                .setDefaultValue(modulePropertyDetails.getDefaultValue());
        final String paramType = modulePropertyDetails.getType();
        if (modulePropertyDetails.getValidationType() != null
            && "tokenSet".equals(modulePropertyDetails.getValidationType())) {
            final Object[] valuesArray = CheckUtil.getModifiableTokens(checkName)
                    .split(COMMA_STRING);
            final String[] valuesStringArray = Arrays.copyOf(valuesArray, valuesArray.length,
                    String[].class);

            if (isMoreThanVarCharSizeLimit(valuesStringArray)) {
                param.setType(RuleParamType.STRING);
            }
            else {
                param.setType(RuleParamType.multipleListOfValues(valuesStringArray));
            }
        }
        else if (paramType.endsWith(OPTION_STRING)) {
            final Object[] valuesArray = getEnumValues(paramType).toArray();
            param.setType(RuleParamType.singleListOfValues(Arrays.copyOf(
                    valuesArray, valuesArray.length, String[].class)));
        }
        else if ("anyTokenTypesSet".equals(paramType)) {
            param.setType(RuleParamType.STRING);
        }
        else {
            param.setType(getPropertyType(modulePropertyDetails));
        }
    }

    /**
     * This check is required since the PARAM_TYPE column has size 512, and exceeding it
     * will result in an error in DB updates.
     *
     * @param values array of values
     * @return true if the size has exceeded the limit
     */
    private static boolean isMoreThanVarCharSizeLimit(String... values) {
        int totalByteSize = 0;
        for (String value : values) {
            final String tokenString = value + COMMA_STRING;
            totalByteSize += tokenString.getBytes(StandardCharsets.UTF_8).length;
        }
        totalByteSize += "'SINGLE_SELECT_LIST,multiple=true,values=\""
                .getBytes(StandardCharsets.UTF_8).length;
        return totalByteSize > PARAM_TYPE_DB_COLUMN_TYPE_SIZE_LIMIT;
    }

    /**
     * Converts property descriptions containing HTML markup or inline Javadoc tags to plain text.
     *
     * @param description raw property description from Checkstyle metadata
     * @return plain-text description suitable for SonarQube rule parameters
     */
    @VisibleForTesting
    @Nullable
    public static String sanitizePropertyDescription(@Nullable String description) {
        final String result;
        if (description == null) {
            result = null;
        }
        else {
            final Matcher matcher = DESCRIPTION_MARKUP_PATTERN.matcher(description);
            final StringBuilder buffer = new StringBuilder(description.length());
            while (matcher.find()) {
                final String replacement;
                if (matcher.group(1) == null) {
                    replacement = "";
                }
                else {
                    replacement = Matcher.quoteReplacement(matcher.group(1));
                }
                matcher.appendReplacement(buffer, replacement);
            }
            matcher.appendTail(buffer);
            final String unescaped = StringEscapeUtils.unescapeHtml4(buffer.toString());
            result = WHITESPACE_PATTERN.matcher(unescaped).replaceAll(" ").trim();
        }
        return result;
    }

    /**
     * Get Sonar specific property type from module property type.
     *
     * @param modulePropertyDetails module property details
     * @return sonar property type
     */
    private static RuleParamType getPropertyType(ModulePropertyDetails modulePropertyDetails) {
        return switch (modulePropertyDetails.getType()) {
            case "boolean" -> RuleParamType.BOOLEAN;
            case "int", "long" -> RuleParamType.INTEGER;
            case "float", "double" -> RuleParamType.FLOAT;
            case null, default -> RuleParamType.STRING;
        };
    }

    /**
     * Get rule tags for checks, either based on package type or from the YML config(if provided).
     *
     * @param checkPackage check name
     * @param configData additional metadata from YML config
     * @return the determined rule tag
     */
    private static String getRuleTag(String checkPackage,
                              SonarRulePropertyLoader.AdditionalRuleProperties configData) {
        String result = null;
        if (configData == null || configData.getTag() == null) {
            final String[] packageTokens = checkPackage.split("\\.");
            if ("puppycrawl".equals(packageTokens[1])) {
                final String temp = packageTokens[packageTokens.length - 2];
                if ("checks".equals(temp)) {
                    result = "misc";
                }
                else {
                    result = temp;
                }
            }
        }
        else {
            result = configData.getTag();
        }
        return result;
    }

    /**
     * Fetch additional module details from a YML config.
     *
     * @param fileName YML config file
     * @return map of additional metadata
     * @throws IllegalStateException if there is an issue loading the file.
     */
    private static Map<String, SonarRulePropertyLoader.AdditionalRuleProperties>
        getAdditionalDetails(String fileName) {

        final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        mapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
        final SonarRulePropertyLoader sonarRulePropertyLoader;
        try (InputStream inputStream = CheckstyleMetadata.class.getResourceAsStream(fileName)) {
            sonarRulePropertyLoader = mapper.readValue(inputStream, SonarRulePropertyLoader.class);
        }
        catch (IOException exception) {
            throw new IllegalStateException("Exception during yaml loading of " + fileName,
                exception);
        }
        final Map<String, SonarRulePropertyLoader.AdditionalRuleProperties> additionalDetails =
                new HashMap<>();
        for (SonarRulePropertyLoader.AdditionalRuleProperties additionalRuleProperties
                : sonarRulePropertyLoader.getRules()) {
            additionalDetails.put(additionalRuleProperties.getRule(), additionalRuleProperties);
        }
        return additionalDetails;
    }

    /**
     * It converts the name received from ModuleDetails to Sonar rule name format
     * e.g. RightCurlyCheck -> Right Curly Check
     *
     * @param checkName the name fetched from ModuleDetails
     * @return modifiedName
     */
    private static String getFullCheckName(String checkName) {
        final int capacity = 1024;
        final StringBuilder result = new StringBuilder(capacity);

        if (MODULE_NAME_EXCEPTIONS.containsKey(checkName)) {
            result.append(MODULE_NAME_EXCEPTIONS.get(checkName));
        }
        else {
            for (int index = 0; index < checkName.length(); index++) {
                result.append(checkName.charAt(index));
                if (index + 1 < checkName.length()
                        && Character.isUpperCase(checkName.charAt(index + 1))) {
                    result.append(' ');
                }
            }
        }
        return result.toString();
    }

    /**
     * Create internal key composed of parents of module.
     *
     * @param moduleDetails module metadata
     * @return internalKey
     */
    private static String getInternalKey(ModuleDetails moduleDetails) {
        String result = "Checker/";
        if ("com.puppycrawl.tools.checkstyle.Checker".equals(moduleDetails.getParent())) {
            result += moduleDetails.getName();
        }
        else {
            result += "TreeWalker/" + moduleDetails.getName();
        }
        return result;
    }

}
