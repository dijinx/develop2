package user;

import com.github.javafaker.Faker;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import step.User;

import java.net.HttpURLConnection;

import static org.hamcrest.CoreMatchers.*;

public class UpdateUserTest {

    private User userCreate;
    private User userUpdate;
    private User userForLoginBeforeUpdate;
    private User userForLoginAfterUpdate;
    private UserPrestep userPrestep;
    private User userForDeletion;

    @Before
    public void setUp() {
        Faker faker = new Faker();
        userCreate = new User(faker.internet().emailAddress(), faker.internet().password(), faker.name().fullName());
        userUpdate = new User(faker.internet().emailAddress(), faker.internet().password(), faker.name().fullName());
        userForLoginBeforeUpdate = new User(userCreate.getEmail(), userCreate.getPassword());
        userForLoginAfterUpdate = new User(userUpdate.getEmail(), userUpdate.getPassword());
        userPrestep = new UserPrestep();
    }

    @Test
    @DisplayName("Update authorized user - all fields")
    public void updateAuthorizedUser() {
        userPrestep.setUser(userCreate);
        userPrestep.createUser();
        userPrestep.setUser(userUpdate);
        userPrestep.setUserLogin(userForLoginBeforeUpdate);
        String token = userPrestep.getAccessToken();
        userPrestep.updateUserWithToken(token)
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_OK)
                .and()
                .body("success", equalTo(true));
        userForDeletion = userForLoginAfterUpdate;
    }

    @Test
    @DisplayName("Update authorized user - email only")
    public void updateAuthorizedUserEmail() {
        Faker faker = new Faker();
        userPrestep.setUser(userCreate);
        userPrestep.createUser();
        userPrestep.setUserLogin(userForLoginBeforeUpdate);
        String token = userPrestep.getAccessToken();
        User userWithNewEmail = new User(faker.internet().emailAddress(), userCreate.getPassword(), userCreate.getName());
        userPrestep.setUser(userWithNewEmail);
        userPrestep.updateUserWithToken(token)
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_OK)
                .and()
                .body("success", equalTo(true))
                .body("user.email", equalTo(userWithNewEmail.getEmail()));
        userForDeletion = new User(userWithNewEmail.getEmail(), userWithNewEmail.getPassword());
    }

    @Test
    @DisplayName("Update authorized user - password only")
    public void updateAuthorizedUserPassword() {
        Faker faker = new Faker();
        userPrestep.setUser(userCreate);
        userPrestep.createUser();
        userPrestep.setUserLogin(userForLoginBeforeUpdate);
        String token = userPrestep.getAccessToken();
        User userWithNewPassword = new User(userCreate.getEmail(), faker.internet().password(), userCreate.getName());
        userPrestep.setUser(userWithNewPassword);
        userPrestep.updateUserWithToken(token)
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_OK)
                .and()
                .body("success", equalTo(true));
        userForDeletion = new User(userWithNewPassword.getEmail(), userWithNewPassword.getPassword());
    }

    @Test
    @DisplayName("Update authorized user - name only")
    public void updateAuthorizedUserName() {
        Faker faker = new Faker();
        userPrestep.setUser(userCreate);
        userPrestep.createUser();
        userPrestep.setUserLogin(userForLoginBeforeUpdate);
        String token = userPrestep.getAccessToken();
        User userWithNewName = new User(userCreate.getEmail(), userCreate.getPassword(), faker.name().fullName());
        userPrestep.setUser(userWithNewName);
        userPrestep.updateUserWithToken(token)
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_OK)
                .and()
                .body("success", equalTo(true))
                .body("user.name", equalTo(userWithNewName.getName()));
        userForDeletion = userForLoginBeforeUpdate;
    }

    @Test
    @DisplayName("Update unauthorized user")
    public void updateUnauthorizedUser() {
        userPrestep.setUser(userCreate);
        userPrestep.createUser();
        userPrestep.setUser(userUpdate);
        userPrestep.updateUserWithoutToken()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_UNAUTHORIZED)
                .and()
                .body("success", equalTo(false));
        userForDeletion = userForLoginBeforeUpdate;
    }

    @Test
    @DisplayName("Update unauthorized user - email only")
    public void updateUnauthorizedUserEmail() {
        Faker faker = new Faker();
        userPrestep.setUser(userCreate);
        userPrestep.createUser();
        User userWithNewEmail = new User(faker.internet().emailAddress(), userCreate.getPassword(), userCreate.getName());
        userPrestep.setUser(userWithNewEmail);
        userPrestep.updateUserWithoutToken()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_UNAUTHORIZED)
                .and()
                .body("success", equalTo(false));
        userForDeletion = userForLoginBeforeUpdate;
    }

    @Test
    @DisplayName("Update unauthorized user - password only")
    public void updateUnauthorizedUserPassword() {
        Faker faker = new Faker();
        userPrestep.setUser(userCreate);
        userPrestep.createUser();
        User userWithNewPassword = new User(userCreate.getEmail(), faker.internet().password(), userCreate.getName());
        userPrestep.setUser(userWithNewPassword);
        userPrestep.updateUserWithoutToken()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_UNAUTHORIZED)
                .and()
                .body("success", equalTo(false));
        userForDeletion = userForLoginBeforeUpdate;
    }

    @Test
    @DisplayName("Update unauthorized user - name only")
    public void updateUnauthorizedUserName() {
        Faker faker = new Faker();
        userPrestep.setUser(userCreate);
        userPrestep.createUser();
        User userWithNewName = new User(userCreate.getEmail(), userCreate.getPassword(), faker.name().fullName());
        userPrestep.setUser(userWithNewName);
        userPrestep.updateUserWithoutToken()
                .then().log().all()
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_UNAUTHORIZED)
                .and()
                .body("success", equalTo(false));
        userForDeletion = userForLoginBeforeUpdate;
    }

    @After
    public void tearDown() {
        if (userForDeletion != null) {
            userPrestep.setUserLogin(userForDeletion);
            userPrestep.deleteUser();
        }
    }
}