package com.ultimatesoftware.banking.people.cmd.tests.unit;

import com.ultimatesoftware.banking.people.cmd.commands.CreatePersonCommand;
import com.ultimatesoftware.banking.people.cmd.commands.ResetPasswordCommand;
import com.ultimatesoftware.banking.people.cmd.commands.UpdateDetailsCommand;
import com.ultimatesoftware.banking.people.cmd.controllers.PersonController;
import com.ultimatesoftware.banking.people.cmd.models.AuthenticationDto;
import com.ultimatesoftware.banking.people.cmd.models.CreatePersonDto;
import com.ultimatesoftware.banking.people.cmd.models.PersonDetailsDto;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PersonControllerUnitTests {
    @InjectMocks
    private PersonController personController;

    @Mock
    private CommandGateway commandGateway;

    private final String id = ObjectId.get().toHexString();

    @Test
    public void onCreate_sendsCreatePersonCommandAndReturnsId() {
        CreatePersonDto dto = new CreatePersonDto("user@test.com", "Password1!", "First", "Last");

        String result = personController.create(dto);

        assertNotNull(result);
        verify(commandGateway, times(1)).send(any(CreatePersonCommand.class));
    }

    @Test
    public void onUpdateDetails_sendsUpdateDetailsCommand() {
        PersonDetailsDto dto = new PersonDetailsDto(id, "First", "Last");

        personController.updateDetails(dto);

        verify(commandGateway, times(1)).send(any(UpdateDetailsCommand.class));
    }

    @Test
    public void onResetPassword_sendsResetPasswordCommand() {
        AuthenticationDto dto = new AuthenticationDto(id, "user@test.com", "Password1!");

        personController.resetPassword(id, dto);

        verify(commandGateway, times(1)).send(any(ResetPasswordCommand.class));
    }
}
