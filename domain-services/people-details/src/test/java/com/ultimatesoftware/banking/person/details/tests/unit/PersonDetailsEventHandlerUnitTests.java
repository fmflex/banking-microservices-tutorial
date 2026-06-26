package com.ultimatesoftware.banking.person.details.tests.unit;

import com.ultimatesoftware.banking.api.repository.Repository;
import com.ultimatesoftware.banking.people.details.eventhandlers.PersonDetailsEventHandler;
import com.ultimatesoftware.banking.people.details.models.PersonDetails;
import com.ultimatesoftware.banking.people.events.DetailsUpdatedEvent;
import com.ultimatesoftware.banking.people.events.PersonCreatedEvent;
import org.axonframework.axonserver.connector.AxonServerConfiguration;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PersonDetailsEventHandlerUnitTests {
    @InjectMocks
    private PersonDetailsEventHandler eventHandler;

    @Mock
    private Repository<PersonDetails> mongoRepository;

    @Mock
    private AxonServerConfiguration axonServerConfiguration;

    private final ObjectId id = ObjectId.get();

    @Test
    public void givenPersonCreatedEvent_whenHandling_thenPersonDetailsAdded() {
        // arrange
        PersonCreatedEvent event = PersonCreatedEvent.builder()
            .id(id)
            .email("user@test.com")
            .password("Password1!")
            .firstName("FirstName")
            .lastName("LastName")
            .build();

        // act
        eventHandler.on(event);

        // assert
        ArgumentCaptor<PersonDetails> captor = ArgumentCaptor.forClass(PersonDetails.class);
        verify(mongoRepository, times(1)).add(captor.capture());
        PersonDetails added = captor.getValue();
        assertEquals(id.toHexString(), added.getHexId());
        assertEquals("FirstName", added.getFirstName());
        assertEquals("LastName", added.getLastName());
    }

    @Test
    public void givenDetailsUpdatedEvent_whenHandling_thenPersonDetailsReplaced() {
        // arrange
        DetailsUpdatedEvent event = DetailsUpdatedEvent.builder()
            .id(id.toHexString())
            .firstName("NewFirst")
            .lastName("NewLast")
            .build();

        // act
        eventHandler.on(event);

        // assert
        ArgumentCaptor<PersonDetails> captor = ArgumentCaptor.forClass(PersonDetails.class);
        verify(mongoRepository, times(1)).replaceOne(eq(id.toHexString()), captor.capture());
        PersonDetails replaced = captor.getValue();
        assertEquals(id.toHexString(), replaced.getHexId());
        assertEquals("NewFirst", replaced.getFirstName());
        assertEquals("NewLast", replaced.getLastName());
    }
}
