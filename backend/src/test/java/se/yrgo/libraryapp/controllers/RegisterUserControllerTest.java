package se.yrgo.libraryapp.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import se.yrgo.libraryapp.dao.UserDao;
import se.yrgo.libraryapp.entities.forms.RegisterUserData;

@MockitoSettings(strictness = Strictness.STRICT_STUBS)
public class RegisterUserControllerTest {
    @Mock private UserDao userDao;

    @Test
    void register_validData_returnsTrue() {
        RegisterUserData data = new RegisterUserData("validuser", "Anna Svensson", "password123");
        when(userDao.register("validuser", "Anna Svensson", "password123")).thenReturn(true);

        RegisterUserController controller = new RegisterUserController(userDao);
        assertThat(controller.register(data)).isTrue();
    }

    @Test
    void register_invalidUsername_returnsFalse() {
        RegisterUserData data = new RegisterUserData("ab", "Anna Svensson", "password123");

        RegisterUserController controller = new RegisterUserController(userDao);
        assertThat(controller.register(data)).isFalse();
    }

    @Test
    void isNameAvailable_delegatesToDao() {
        when(userDao.isNameAvailable("free")).thenReturn(true);
        when(userDao.isNameAvailable("taken")).thenReturn(false);

        RegisterUserController controller = new RegisterUserController(userDao);
        assertThat(controller.isNameAvailable("free")).isTrue();
        assertThat(controller.isNameAvailable("taken")).isFalse();
    }
}
