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

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CheckstyleSeverityUtilsTest {

    @Test
    void testToSeverityString() {
        assertThat(CheckstyleSeverityUtils.toSeverity("BLOCKER")).isEqualTo("error");
        assertThat(CheckstyleSeverityUtils.toSeverity("CRITICAL")).isEqualTo("error");
        assertThat(CheckstyleSeverityUtils.toSeverity("MAJOR")).isEqualTo("warning");
        assertThat(CheckstyleSeverityUtils.toSeverity("MINOR")).isEqualTo("info");
        assertThat(CheckstyleSeverityUtils.toSeverity("INFO")).isEqualTo("info");
    }

    @Test
    void testToSeverityWrongString() {
        final IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> CheckstyleSeverityUtils.toSeverity("nothing"));
        assertThat(exception.getMessage()).isEqualTo("Priority not supported: nothing");
    }

    @Test
    void privateConstructor() throws NoSuchMethodException {
        final Constructor<CheckstyleSeverityUtils> constructor = CheckstyleSeverityUtils.class
                .getDeclaredConstructor();

        assertThat(Modifier.isPrivate(constructor.getModifiers())).isTrue();
        Assertions.assertThrows(IllegalAccessException.class, constructor::newInstance);
    }

}
