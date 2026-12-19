package se.yrgo.libraryapp.integrations;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
public class RegisterUserIntegrationTest {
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

    private HttpResponse<String> postJson(int port, String path, String json)
            throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url(port, path)))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(json))
                .build();
        return client.send(req, BodyHandlers.ofString());
    }

    private HttpResponse<String> register(int port, String name, String realName, String password)
            throws IOException, InterruptedException {
        String json = "{\"name\":\"" + name + "\",\"realName\":\"" + realName
                + "\",\"password\":\"" + password + "\"}";
        return postJson(port, "/register", json);
    }

    private HttpResponse<String> login(int port, String username, String password)
            throws IOException, InterruptedException {
        String json = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        return postJson(port, "/login", json);
    }

    @Test
    public void canRegisterNewUserAndLogin(int serverPort) throws IOException, InterruptedException {
        HttpResponse<String> registerResp = register(serverPort, "newuser1", "Nina Ny", "hemligt123");
        assertEquals(HttpURLConnection.HTTP_OK, registerResp.statusCode());
        assertEquals("true", registerResp.body());

        // name is already taken
        assertEquals("false", get(serverPort, "/register/available?name=newuser1").body());

        // the new user can log in with their password
        HttpResponse<String> loginResp = login(serverPort, "newuser1", "hemligt123");
        assertEquals(HttpURLConnection.HTTP_OK, loginResp.statusCode());
    }

    @Test
    public void cannotRegisterTakenUsername(int serverPort) throws IOException, InterruptedException {
        // "test" already exists in testdata
        HttpResponse<String> resp = register(serverPort, "test", "Tess Test", "hemligt123");

        assertEquals("false", resp.body());
    }

    @Test
    public void cannotRegisterInvalidUsername(int serverPort) throws IOException, InterruptedException {
        // blank space is not allowed in username
        HttpResponse<String> resp = register(serverPort, "bad name", "Nils Nilsson", "hemligt123");

        assertEquals("false", resp.body());
        assertEquals("true", get(serverPort, "/register/available?name=bad%20name").body());
    }

    @Test
    public void cannotRegisterRealNameWithBadWord(int serverPort) throws IOException, InterruptedException {
        // "forbidden" exists in the list of bad words
        HttpResponse<String> resp = register(serverPort, "newuser2", "Anna forbidden", "hemligt123");

        assertEquals("false", resp.body());
        assertEquals("true", get(serverPort, "/register/available?name=newuser2").body());
    }
}