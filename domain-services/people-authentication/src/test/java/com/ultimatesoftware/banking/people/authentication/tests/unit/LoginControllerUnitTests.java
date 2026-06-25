package com.ultimatesoftware.banking.people.authentication.tests.unit;

import com.ultimatesoftware.banking.api.repository.Repository;
import com.ultimatesoftware.banking.people.authentication.controllers.LoginController;
import com.ultimatesoftware.banking.people.authentication.models.Authentication;
import com.ultimatesoftware.banking.people.authentication.models.AuthenticationDto;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.reactivex.Single;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LoginControllerUnitTests {
    @InjectMocks
    private LoginController loginController;

    @Mock
    private Repository<Authentication> mongoRepository;

    private static final String email = "test@example.com";
    private static final String password = "Thisis@test";

    private void setupUsers() {
        List<Authentication> users = Collections.singletonList(
            new Authentication(ObjectId.get(), email, password));
        when(mongoRepository.findMany()).thenReturn(Single.just(users));
    }

    @Test
    public void givenValidCredentials_whenLoggingIn_thenReturnsOk() {
        setupUsers();

        HttpResponse response = loginController.login(new AuthenticationDto(email, password));

        assertEquals(HttpStatus.OK, response.getStatus());
    }

    @Test
    public void givenWrongPassword_whenLoggingIn_thenReturnsUnauthorized() {
        setupUsers();

        HttpResponse response = loginController.login(new AuthenticationDto(email, "wrong"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatus());
    }

    @Test
    public void givenUnknownEmail_whenLoggingIn_thenReturnsUnauthorized() {
        setupUsers();

        HttpResponse response =
            loginController.login(new AuthenticationDto("unknown@example.com", password));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatus());
    }

    @Test
    public void givenNoRegisteredUsers_whenLoggingIn_thenReturnsUnauthorized() {
        when(mongoRepository.findMany()).thenReturn(Single.just(Collections.emptyList()));

        HttpResponse response = loginController.login(new AuthenticationDto(email, password));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatus());
    }
}
