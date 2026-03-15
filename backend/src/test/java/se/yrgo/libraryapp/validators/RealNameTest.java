package se.yrgo.libraryapp.validators;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

public class RealNameTest {
    @Test
    void normalName_shouldReturnTrue() {
        assertThat(RealName.validate("Anna Svensson")).isTrue();
    }

    @Test
    void nameWithBadWord_shouldReturnFalse() {
        assertThat(RealName.validate("Anna testbadword")).isFalse();
    }

    @Test
    void nameWithAnotherBadWord_shouldReturnFalse() {
        assertThat(RealName.validate("forbidden name")).isFalse();
    }

    @Test
    void leetSpakBadWord_shouldReturnFalse() {
        //t3stb4dw0rd -> testbadword after unleet
        assertThat(RealName.validate("Anna t3stb4dw0rd")).isFalse();
    }

    @Test
    void emptyString_shouldReturnTrue() {
        //Empty string doesn't give any words to check
        assertThat(RealName.validate("")).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Anna Karlsson", "Erik Johansson", "Maria Nilsson"})
    void commonSwedishNames_shouldReturnTrue(String name) {
        assertThat(RealName.validate(name)).isTrue();
    }

    @Test
    void badWordAsFirstWord_shouldReturnFalse() {
        //The bug: the first word is not controlled!
        assertThat(RealName.validate("testbadword Svensson")).isFalse();
    }
}
