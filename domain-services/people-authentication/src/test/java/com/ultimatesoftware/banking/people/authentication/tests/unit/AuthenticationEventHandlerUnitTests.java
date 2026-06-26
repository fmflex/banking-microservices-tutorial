package com.ultimatesoftware.banking.people.authentication.tests.unit;

import com.mongodb.client.result.UpdateResult;
import com.ultimatesoftware.banking.api.repository.Repository;
import com.ultimatesoftware.banking.people.authentication.eventhandlers.AuthenticationEventHandler;
import com.ultimatesoftware.banking.people.authentication.models.Authentication;
import com.ultimatesoftware.banking.people.events.PasswordResetEvent;
import com.ultimatesoftware.banking.people.events.PersonCreatedEvent;
import io.reactivex.Maybe;
import io.reactivex.Single;
import org.axonframework.axonserver.connector.AxonServerConfiguration;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthenticationEventHandlerUnitTests {
    @InjectMocks
    private AuthenticationEventHandler authenticationEventHandler;

    @Mock
    private AxonServerConfiguration axonServerConfiguration;

    @Mock
    private Repository<Authentication> mongoRepository;

    private static final String email = "test@example.com";
    private static final String password = "Thisis@test";

    @Test
    public void givenPersonCreatedEvent_whenHandling_thenAuthenticationAdded() {
        // Arrange
        ObjectId id = ObjectId.get();
        when(mongoRepository.add(any())).thenReturn(
            Single.just(new Authentication(id, email, password)));

        // Act
        authenticationEventHandler.on(PersonCreatedEvent.builder()
            .id(id)
            .email(email)
            .password(password)
            .firstName("Test")
            .lastName("User")
            .build());

        // Assert
        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(mongoRepository, times(1)).add(captor.capture());
        assertEquals(id, captor.getValue().getId());
        assertEquals(email, captor.getValue().getEmail());
        assertEquals(password, captor.getValue().getPassword());
    }

    @Test
    public void givenPasswordResetEvent_whenHandling_thenAuthenticationReplaced() {
        // Arrange
        ObjectId id = ObjectId.get();
        String newPassword = "NewPass@123";
        when(mongoRepository.replaceOne(eq(id.toHexString()), any())).thenReturn(
            Maybe.just(UpdateResult.acknowledged(1, 1L, null)));

        // Act
        authenticationEventHandler.on(PasswordResetEvent.builder()
            .id(id.toHexString())
            .email(email)
            .password(newPassword)
            .build());

        // Assert
        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(mongoRepository, times(1)).replaceOne(eq(id.toHexString()), captor.capture());
        assertEquals(newPassword, captor.getValue().getPassword());
        assertEquals(email, captor.getValue().getEmail());
    }
}
