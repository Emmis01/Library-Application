package se.yrgo.libraryapp.validators;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

public class UtilsTest {
    //onlyLettersAndWhiteSpace
    @Test
    void onlyLetters_shouldReturnLowerCase() {
        assertThat(Utils.onlyLettersAndWhitespace("Hello")).isEqualTo("hello");
    }

    @Test
    void lettersAndSpaces_shouldKeepSpaces() {
        assertThat(Utils.onlyLettersAndWhitespace("Hello World")).isEqualTo("hello world");
    }

    @Test
    void numbersAndSymbols_shouldBeRemoved() {
        assertThat(Utils.onlyLettersAndWhitespace("abc123!")).isEqualTo("abc");
    }

    @Test
    void emptyString_shouldReturnEmpty() {
        assertThat(Utils.onlyLettersAndWhitespace("")).isEqualTo("");
    }

    @Test
    void onlyNumbers_shouldReturnEmpty() {
        assertThat(Utils.onlyLettersAndWhitespace("12345")).isEqualTo("");
    }

    //cleanAndUnLeet
    @Test
    void leetSpeakNumbers_shouldBeConverted() {
        //4 -> a, 3 -> e
        assertThat(Utils.cleanAndUnLeet("h3llo")).isEqualTo("hello");
    }

    @Test
    void mixedLeet_shouldConvertAndLowerCase() {
        assertThat(Utils.cleanAndUnLeet("4BC")).isEqualTo("abc");
    }

    @Test
    void regularText_shouldOnlyBeLowercase() {
        assertThat(Utils.cleanAndUnLeet("Hello World")).isEqualTo("hello world");
    }

    @Test
    void specialChars_shouldBeRemoved() {
        assertThat(Utils.cleanAndUnLeet("hello!")).isEqualTo("hello");
    }

    @ParameterizedTest
    @ValueSource(strings = {"6", "8"})
    void leetSix_and_eight_bothMaptoB(String input) {
        //Both 6 and 8 should map to 'b' in leetMap
        assertThat(Utils.cleanAndUnLeet(input)).isEqualTo("b");
    }
}
