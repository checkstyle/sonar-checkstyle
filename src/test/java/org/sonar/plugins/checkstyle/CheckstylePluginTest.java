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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Test;
import org.sonar.api.Plugin;
import org.sonar.api.config.PropertyDefinition;

class CheckstylePluginTest {

    @Test
    void testGetExtensions() {
        assertThat(CheckstylePlugin.getExtensions()).hasSize(9);
        assertThat(CheckstylePlugin.getExtensions())
                .filteredOn(ext -> {
                    return ext instanceof PropertyDefinition
                            && !CheckstyleConfiguration.PROPERTY_GENERATE_XML.equals(
                                    ((PropertyDefinition) ext).key());
                })
                .hasSize(3)
                .allMatch(ext -> {
                    final String description = ((PropertyDefinition) ext).description();
                    return description != null && description.contains("Checkstyle");
                });
    }

    @Test
    void testDefine() {
        final Plugin.Context context = mock(Plugin.Context.class);

        final CheckstylePlugin plugin = new CheckstylePlugin();
        plugin.define(context);
        verify(context, times(1)).addExtensions(anyList());
    }

    @Test
    void testReadDescriptionMissingResource() {
        assertThatThrownBy(() -> CheckstylePlugin.readDescription("missing-resource.html"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Resource not found: missing-resource.html");
    }

    @Test
    void testReadDescriptionIoFailure() throws IOException {
        try (InputStream failingStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("simulated failure");
            }
        }) {
            assertThatThrownBy(
                    () -> CheckstylePlugin.readDescription(failingStream, "broken.html"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Failed to read resource: broken.html");
        }
    }

}
