package se.yrgo.libraryapp.controllers;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import io.jooby.Context;
import se.yrgo.libraryapp.dao.*;
import se.yrgo.libraryapp.entities.*;
import se.yrgo.libraryapp.services.UserService;

@MockitoSettings(strictness = Strictness.STRICT_STUBS)
public class LoginControllerTest {
    @Mock private UserService userService;
    @Mock private RoleDao roleDao;
    @Mock private SessionDao sessionDao;
    @Mock private Context context;

    @Test
    void isLoggedIn_withNullCookie_returnsEmptyList() {
        LoginController controller = new LoginController(userService, roleDao, sessionDao);
        List<Role> roles = controller.isLoggedIn(null);
        assertThat(roles).isEmpty();
    }

    @Test
    void isLoggedIn_withInvalidCookie_returnsEmptyList() {
        LoginController controller = new LoginController(userService, roleDao, sessionDao);
        List<Role> roles = controller.isLoggedIn("not-a-valid-uuid");
        assertThat(roles).isEmpty();
    }

    @Test
    void isLoggedIn_withValidSession_returnsRoles() {
        final UUID sessionId = UUID.randomUUID();
        final UserId userId = UserId.of(1);
        final List<Role> expectedRoles = List.of(Role.USER);

        when(sessionDao.validate(sessionId)).thenReturn(userId);
        when(roleDao.get(userId)).thenReturn(expectedRoles);

        LoginController controller = new LoginController(userService, roleDao, sessionDao);
        List<Role> roles = controller.isLoggedIn(sessionId.toString());

        assertThat(roles).isEqualTo(expectedRoles);
    }
}
