package se.yrgo.libraryapp.validators;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

public class UsernameTest {
    //Accepted usernames
    @ParameterizedTest
    @ValueSource(strings = {"bosse", "anna1", "user.name", "user_name", "user@mail", "abvd"})
    void validUsernames_shouldReturnTrue(String name) {
        assertThat(Username.validate(name)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"user123", "test99", "abc1"})
    void usernamesWithDigits_shouldReturnTrue(String name) {
        //Numbers are allowed according to the documentation
        assertThat(Username.validate(name)).isTrue();
    }

    //Not accepted usernames
    @ParameterizedTest
    @ValueSource(strings = {"ab", "abc", "x y z w", "na me", "user!"})
    void invalidUsernames_shouldReturnFalse(String name) {
        assertThat(Username.validate(name)).isFalse();
    }

    @ParameterizedTest
    @EmptySource
    void emptyUsername_shouldReturnFalse(String name) {
        assertThat(Username.validate(name)).isFalse();
    }

    @Test
    void nullUsername_shouldThrowException() {
        //Validate() will throw NullPointerException if name is null
        org.junit.jupiter.api.Assertions.assertThrows(
            NullPointerException.class,
            () -> Username.validate(null)
        );
    }

    //Edge values (limit values for length)
    @Test
    void exactlyThreeChars_shouldReturnFalse() {
        assertThat(Username.validate("abc")).isFalse();
    }
    
    @Test
    void exactlyFourChars_shouldReturnTrue() {
        assertThat(Username.validate("abcd")).isTrue();
    }
}
