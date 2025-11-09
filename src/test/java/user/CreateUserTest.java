package user;

import com.github.javafaker.Faker;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import step.User;

import java.net.HttpURLConnection;

import static org.hamcrest.CoreMatchers.*;

public class CreateUserTest {

    private User userCreate;
    private User userLogin;
    private UserPrestep userPrestep;
    private boolean userWasCreated;

    @Before
    public void setUp() {
        Faker faker = new Faker();
        userCreate = new User(faker.internet().emailAddress(), faker.internet().password(), faker.name().fullName());
        userLogin = new User(userCreate.getEmail(), userCreate.getPassword());
        userPrestep = new UserPrestep();
        userWasCreated = false;
    }

    @Test
    @DisplayName("Create user happy path")
    public void createUser() {
        userPrestep.setUser(userCreate);
        userPrestep.setUserLogin(userLogin);
        userPrestep.createUser()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_OK)
                .and()
                .body("success", equalTo(true));
        userWasCreated = true;
    }

    @Test
    @DisplayName("Create duplicate user")
    public void createTheSameUser() {
        userPrestep.setUser(userCreate);
        userPrestep.setUserLogin(userLogin);
        userPrestep.createUser();
        userWasCreated = true;
        userPrestep.setUser(userCreate);
        userPrestep.setUserLogin(userLogin);
        userPrestep.createUser()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_FORBIDDEN)
                .and()
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Create user with empty body request")
    public void createInvalidUser() {
        userPrestep.setUser(new User());
        userPrestep.createUser()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_FORBIDDEN)
                .and()
                .body("message", equalTo("Email, password and name are required fields"));
        // userWasCreated остается false, пользователь не был создан
    }

    @Test
    @DisplayName("Create user without email")
    public void createUserWithoutEmail() {
        Faker faker = new Faker();
        User userWithoutEmail = new User(null, faker.internet().password(), faker.name().fullName());
        userPrestep.setUser(userWithoutEmail);
        userPrestep.createUser()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_FORBIDDEN)
                .and()
                .body("message", equalTo("Email, password and name are required fields"));
        // userWasCreated остается false, пользователь не был создан
    }

    @Test
    @DisplayName("Create user without password")
    public void createUserWithoutPassword() {
        Faker faker = new Faker();
        User userWithoutPassword = new User(faker.internet().emailAddress(), null, faker.name().fullName());
        userPrestep.setUser(userWithoutPassword);
        userPrestep.createUser()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_FORBIDDEN)
                .and()
                .body("message", equalTo("Email, password and name are required fields"));
        // userWasCreated остается false, пользователь не был создан
    }

    @Test
    @DisplayName("Create user without name")
    public void createUserWithoutName() {
        Faker faker = new Faker();
        User userWithoutName = new User(faker.internet().emailAddress(), faker.internet().password(), null);
        userPrestep.setUser(userWithoutName);
        userPrestep.createUser()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_FORBIDDEN)
                .and()
                .body("message", equalTo("Email, password and name are required fields"));
        // userWasCreated остается false, пользователь не был создан
    }

    @After
    public void tearDown() {
        // Удаляем пользователя только если он был успешно создан
        if (userWasCreated && userLogin != null && userLogin.getEmail() != null && userLogin.getPassword() != null) {
            userPrestep.setUserLogin(userLogin);
            userPrestep.deleteUser();
        }
    }
}