package se.yrgo.libraryapp.dao;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import se.yrgo.libraryapp.entities.*;

@Tag("integration")
@Testcontainers
public class UserDaoIntegrationTest {
    @Container
    private static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0.29");

    private static DataSource ds;

    @BeforeAll
    static void setup() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(mysql.getJdbcUrl());
        hikariConfig.setUsername(mysql.getUsername());
        hikariConfig.setPassword(mysql.getPassword());
        hikariConfig.setDriverClassName(mysql.getDriverClassName());
        UserDaoIntegrationTest.ds = new HikariDataSource(hikariConfig);

        Flyway flyway = Flyway.configure().dataSource(ds).load();
        flyway.migrate();
    }

    @Test
    void getUserById_existingUser_returnUser() {
        final String username = "test";
        final UserId userId = UserId.of(1);

        UserDao userDao = new UserDao(ds);
        Optional<User> maybeUser = userDao.get(Integer.toString(userId.getId()));

        assertThat(maybeUser).isPresent();
        assertThat(maybeUser.get().getName()).isEqualTo(username);
        assertThat(maybeUser.get().getId()).isEqualTo(userId);
    }

    @Test
    void getUserById_nonExistingUser_returnsEmpty() {
        UserDao userDao = new UserDao(ds);
        assertThat(userDao.get("9999")).isEmpty();
    }

    @Test
    void getLoginInfo_existingUser_returnsLoginInfo() {
        UserDao userDao = new UserDao(ds);
        Optional<LoginInfo> info = userDao.getLoginInfo("test");

        assertThat(info).isPresent();
        assertThat(info.get().getUserId()).isEqualTo(UserId.of(1));
    }

    @Test
    void getLoginInfor_nonExistingUser_returnsEmpty() {
        UserDao userDao = new UserDao(ds);
        assertThat(userDao.getLoginInfo("notexists")).isEmpty();
    }

    @Test
    void isNameAvaliable_existingName_returnsFalse() {
        UserDao userDao = new UserDao(ds);
        assertThat(userDao.isNameAvailable("test")).isFalse();
    }

    @Test
    void isNameAvailable_newName_returnsTrue() {
        UserDao userDao = new UserDao(ds);
        assertThat(userDao.isNameAvailable("newuser123")).isTrue();
    }
}