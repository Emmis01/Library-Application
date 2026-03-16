package se.yrgo.libraryapp.dao;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.sql.*;
import java.util.UUID;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.pac4j.core.exception.CredentialsException;

import se.yrgo.libraryapp.entities.UserId;

@MockitoSettings(strictness = Strictness.STRICT_STUBS)
public class SessionDaoTest {
    @Mock private DataSource ds;
    @Mock private Connection conn;
    @Mock private Statement stmt;
    @Mock private ResultSet rs;

    @Test
    void validate_validNonExpiredSession_returnUserId() throws SQLException {
        final UUID sessionId = UUID.randomUUID();
        final UserId expectedUserId = UserId.of(1);
        final Timestamp recentTimestamp = new Timestamp(System.currentTimeMillis());

        when(ds.getConnection()).thenReturn(conn);
        when(conn.createStatement()).thenReturn(stmt);
        when(stmt.executeQuery(anyString())).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getInt("user_id")).thenReturn(expectedUserId.getId());
        when(rs.getTimestamp("created")).thenReturn(recentTimestamp);

        SessionDao sessionDao = new SessionDao(ds);
        assertThat(sessionDao.validate(sessionId)).isEqualTo(expectedUserId);
    }

    @Test
    void validate_expiredSession_throwsCredentialsException() throws SQLException {
        final UUID sessionId = UUID.randomUUID();
        final long eightDaysAgo = System.currentTimeMillis() - (8L * 24 * 60 * 60 * 1000);
        final Timestamp expiredTimestamp = new Timestamp(eightDaysAgo);

        when(ds.getConnection()).thenReturn(conn);
        when(conn.createStatement()).thenReturn(stmt);
        when(stmt.executeQuery(anyString())).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getInt("user_id")).thenReturn(1);
        when(rs.getTimestamp("created")).thenReturn(expiredTimestamp);

        SessionDao sessionDao = new SessionDao(ds);
        assertThatThrownBy(() -> sessionDao.validate(sessionId))
            .isInstanceOf(CredentialsException.class);
    }

    @Test
    void validate_nonExistentSession_throwsCredentialsException() throws SQLException {
        final UUID sessionId = UUID.randomUUID();

        when(ds.getConnection()).thenReturn(conn);
        when(conn.createStatement()).thenReturn(stmt);
        when(stmt.executeQuery(anyString())).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        SessionDao sessionDao = new SessionDao(ds);
        assertThatThrownBy(() -> sessionDao.validate(sessionId))
            .isInstanceOf(CredentialsException.class);
    }
}
