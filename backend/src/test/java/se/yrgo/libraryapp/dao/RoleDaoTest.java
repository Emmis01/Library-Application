package se.yrgo.libraryapp.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.sql.*;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import se.yrgo.libraryapp.entities.*;

@MockitoSettings(strictness = Strictness.STRICT_STUBS)
public class RoleDaoTest {
    @Mock private DataSource ds;
    @Mock private Connection conn;
    @Mock private Statement stmt;
    @Mock private ResultSet rs;

    @Test
    void getRoles_userWithAdminRole_returnsAdmin() throws SQLException {
        when(ds.getConnection()).thenReturn(conn);
        when(conn.createStatement()).thenReturn(stmt);
        when(stmt.executeQuery(anyString())).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        when(rs.getString("r.role")).thenReturn("admin");

        RoleDao roleDao = new RoleDao(ds);
        var roles = roleDao.get(UserId.of(1));

        assertThat(roles).containsExactly(Role.ADMIN);
    }

    @Test
    void getRoles_userWithNoRoles_returnsEmptyList() throws SQLException {
        when(ds.getConnection()).thenReturn(conn);
        when(conn.createStatement()).thenReturn(stmt);
        when(stmt.executeQuery(anyString())).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        RoleDao roleDao = new RoleDao(ds);
        var roles = roleDao.get(UserId.of(99));

        assertThat(roles).isEmpty();
    }
}
