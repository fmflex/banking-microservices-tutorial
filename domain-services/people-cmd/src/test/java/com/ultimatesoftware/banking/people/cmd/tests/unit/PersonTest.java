package com.ultimatesoftware.banking.people.cmd.tests.unit;

import com.ultimatesoftware.banking.people.cmd.aggregates.Person;
import com.ultimatesoftware.banking.people.cmd.commands.CreatePersonCommand;
import com.ultimatesoftware.banking.people.cmd.commands.ResetPasswordCommand;
import com.ultimatesoftware.banking.people.cmd.commands.UpdateDetailsCommand;
import com.ultimatesoftware.banking.people.cmd.exceptions.InvalidPasswordException;
import com.ultimatesoftware.banking.people.cmd.models.AuthenticationDto;
import com.ultimatesoftware.banking.people.cmd.models.CreatePersonDto;
import com.ultimatesoftware.banking.people.cmd.models.PersonDetailsDto;
import com.ultimatesoftware.banking.people.events.DetailsUpdatedEvent;
import com.ultimatesoftware.banking.people.events.PasswordResetEvent;
import com.ultimatesoftware.banking.people.events.PersonCreatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PersonTest {
    private FixtureConfiguration<Person> fixture;

    private static final String email = "user@test.com";
    private static final String password = "Password1!";
    private static final String firstName = "First";
    private static final String lastName = "Last";

    @BeforeEach
    public void setUp() {
        fixture = new AggregateTestFixture<>(Person.class);
    }

    @Test
    public void givenValidPerson_whenCreating_thenPersonCreatedEventEmitted() {
        CreatePersonCommand command =
            new CreatePersonCommand(new CreatePersonDto(email, password, firstName, lastName));

        fixture.given()
            .when(command)
            .expectEvents(PersonCreatedEvent.builder()
                .id(command.getId())
                .email(email)
                .password(password)
                .firstName(firstName)
                .lastName(lastName)
                .build());
    }

    @Test
    public void givenPerson_whenResettingPassword_thenPasswordResetEventEmitted() {
        CreatePersonCommand createCommand =
            new CreatePersonCommand(new CreatePersonDto(email, password, firstName, lastName));
        String id = createCommand.getId().toHexString();
        String newPassword = "NewPassword1!";
        ResetPasswordCommand resetCommand =
            new ResetPasswordCommand(new AuthenticationDto(id, email, newPassword));

        fixture.givenCommands(createCommand)
            .when(resetCommand)
            .expectEvents(PasswordResetEvent.builder()
                .id(id)
                .email(email)
                .password(newPassword)
                .build());
    }

    @Test
    public void givenPerson_whenResettingWithInvalidPassword_thenInvalidPasswordException() {
        CreatePersonCommand createCommand =
            new CreatePersonCommand(new CreatePersonDto(email, password, firstName, lastName));
        String id = createCommand.getId().toHexString();
        ResetPasswordCommand resetCommand =
            new ResetPasswordCommand(new AuthenticationDto(id, email, "short"));

        fixture.givenCommands(createCommand)
            .when(resetCommand)
            .expectException(InvalidPasswordException.class);
    }

    @Test
    public void givenCreatedAndResetEvents_whenReconstituting_thenPasswordReflectsReset() {
        ObjectId id = new ObjectId();
        String newPassword = "NewPassword1!";
        Person person = new Person();
        person.on(PersonCreatedEvent.builder()
            .id(id).email(email).password(password).firstName(firstName).lastName(lastName).build());
        person.on(PasswordResetEvent.builder()
            .id(id.toHexString()).email(email).password(newPassword).build());

        assertEquals(newPassword, person.getPassword());
    }

    @Test
    public void givenPerson_whenUpdatingDetails_thenDetailsUpdatedEventEmitted() {
        CreatePersonCommand createCommand =
            new CreatePersonCommand(new CreatePersonDto(email, password, firstName, lastName));
        String id = createCommand.getId().toHexString();
        UpdateDetailsCommand updateCommand =
            new UpdateDetailsCommand(new PersonDetailsDto(id, "NewFirst", "NewLast"));

        fixture.givenCommands(createCommand)
            .when(updateCommand)
            .expectEvents(DetailsUpdatedEvent.builder()
                .id(id)
                .firstName("NewFirst")
                .lastName("NewLast")
                .build());
    }
}
