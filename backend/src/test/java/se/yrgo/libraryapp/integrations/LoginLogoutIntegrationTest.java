package se.yrgo.libraryapp.integrations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.CookieManager;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import io.jooby.JoobyTest;
import se.yrgo.libraryapp.App;

@Tag("integration")
@Testcontainers
@JoobyTest(value = App.class, factoryMethod = "createApp")
public class LoginLogoutIntegrationTest {
    private static final String USERNAME = "test";
    private static final String PASSWORD = "yrgoP4ssword";

    @Container
    private static MySQLContainer<?> mySQLContainer = new MySQLContainer<>("mysql:8.0.29");

    private HttpClient client;

    public static App createApp() {
        System.setProperty("db.url", mySQLContainer.getJdbcUrl());
        System.setProperty("db.user", mySQLContainer.getUsername());
        System.setProperty("db.password", mySQLContainer.getPassword());

        return new App();
    }

    @AfterAll
    static void reset() {
        System.clearProperty("db.url");
        System.clearProperty("db.user");
        System.clearProperty("db.password");
    }

    // New client (with their own cookie) for each test, so the tests don't affect each other
    @BeforeEach
    void createClient() {
        client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    }

    private static String url(int port, String path) {
        return "http://localhost:" + port + path;
    }

    private HttpResponse<String> get(int port, String path) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url(port, path))).build();
        return client.send(req, BodyHandlers.ofString());
    }

    private HttpResponse<String> login(int port, String username, String password)
            throws IOException, InterruptedException {
        String json = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        HttpRequest req = HttpRequest.newBuilder(URI.create(url(port, "/login")))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(json))
                .build();
        return client.send(req, BodyHandlers.ofString());
    }

    @Test
    public void alwaysOkToLogout(int serverPort) throws IOException, InterruptedException {
        HttpResponse<String> resp = get(serverPort, "/logout");

        assertEquals("", resp.body());
        assertEquals(HttpURLConnection.HTTP_OK, resp.statusCode());
    }

    @Test
    public void canLoginAndLogout(int serverPort) throws IOException, InterruptedException {
        HttpResponse<String> loginResp = login(serverPort, USERNAME, PASSWORD);
        assertEquals(HttpURLConnection.HTTP_OK, loginResp.statusCode());
        assertTrue(loginResp.headers().firstValue("Set-Cookie").orElse("").startsWith("session="));

        // logged in: we have at least one role
        assertNotEquals("[]", get(serverPort, "/login/check").body());

        HttpResponse<String> logoutResp = get(serverPort, "/logout");
        assertEquals(HttpURLConnection.HTTP_OK, logoutResp.statusCode());

        // logged off: no more roles
        assertEquals("[]", get(serverPort, "/login/check").body());
    }

    @Test
    public void cannotLoginWithWrongUser(int serverPort) throws IOException, InterruptedException {
        HttpResponse<String> loginResp = login(serverPort, "doesnotexist", PASSWORD);

        assertEquals(HttpURLConnection.HTTP_UNAUTHORIZED, loginResp.statusCode());
        assertEquals("[]", loginResp.body());

        // still not logged in
        assertEquals("[]", get(serverPort, "/login/check").body());
    }
}