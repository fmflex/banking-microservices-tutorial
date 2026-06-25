package com.ultimatesoftware.banking.account.cmd.tests.unit;

import com.ultimatesoftware.banking.account.cmd.commands.CancelTransferCommand;
import com.ultimatesoftware.banking.account.cmd.commands.CreditAccountCommand;
import com.ultimatesoftware.banking.account.cmd.commands.DebitAccountCommand;
import com.ultimatesoftware.banking.account.cmd.commands.ReleaseAccountCommand;
import com.ultimatesoftware.banking.account.cmd.commands.RevertAccountBalanceCommand;
import com.ultimatesoftware.banking.account.cmd.sagas.TransactionSaga;
import com.ultimatesoftware.banking.account.events.TransferCanceledEvent;
import com.ultimatesoftware.banking.account.events.TransferDepositConcludedEvent;
import com.ultimatesoftware.banking.account.events.TransferFailedEvent;
import com.ultimatesoftware.banking.account.events.TransferTransactionStartedEvent;
import com.ultimatesoftware.banking.account.events.TransferWithdrawConcludedEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class TransactionSagaUnitTests {
    private static final String accountId = ObjectId.get().toHexString();
    private static final String destinationId = ObjectId.get().toHexString();
    private static final String transactionId = "5c86d04877970c1fd879a36f";
    private final double amount = 100;

    private TransactionSaga saga;
    private CommandGateway commandGateway;

    @BeforeEach
    public void setUp() throws Exception {
        saga = new TransactionSaga();
        commandGateway = mock(CommandGateway.class);
        Field field = TransactionSaga.class.getDeclaredField("commandGateway");
        field.setAccessible(true);
        field.set(saga, commandGateway);
    }

    private void startTransfer() {
        saga.handle(TransferTransactionStartedEvent.builder()
            .id(accountId)
            .destinationAccountId(destinationId)
            .amount(amount)
            .transactionId(transactionId)
            .build());
    }

    @Test
    public void onTransactionStarted_debitCommandDispatched() {
        startTransfer();

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(commandGateway, times(1)).send(captor.capture());
        assertTrue(captor.getValue() instanceof DebitAccountCommand);
        DebitAccountCommand command = (DebitAccountCommand) captor.getValue();
        assertEquals(accountId, command.getId().toHexString());
        assertEquals(amount, command.getAmount());
        assertEquals(transactionId, command.getTransactionId());
        assertTrue(command.isTransfer());
    }

    @Test
    public void onTransferWithdrawConcluded_creditCommandDispatched() {
        startTransfer();
        reset(commandGateway);

        saga.handle(TransferWithdrawConcludedEvent.builder()
            .id(accountId)
            .amount(amount)
            .balance(amount)
            .transactionId(transactionId)
            .build());

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(commandGateway, times(1)).send(captor.capture());
        assertTrue(captor.getValue() instanceof CreditAccountCommand);
        CreditAccountCommand command = (CreditAccountCommand) captor.getValue();
        assertEquals(destinationId, command.getId().toHexString());
        assertEquals(amount, command.getAmount());
        assertTrue(command.isTransfer());
    }

    @Test
    public void onTransferFailed_cancelCommandDispatched() {
        startTransfer();
        reset(commandGateway);

        saga.handle(TransferFailedEvent.builder()
            .id(accountId)
            .transactionId(transactionId)
            .msg("not eligible")
            .build());

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(commandGateway, times(1)).send(captor.capture());
        assertTrue(captor.getValue() instanceof CancelTransferCommand);
        CancelTransferCommand command = (CancelTransferCommand) captor.getValue();
        assertEquals(accountId, command.getId().toHexString());
        assertEquals("not eligible", command.getMsg());
    }

    @Test
    public void onTransferCanceledAfterWithdraw_balanceReverted() {
        startTransfer();
        saga.handle(TransferWithdrawConcludedEvent.builder()
            .id(accountId)
            .amount(amount)
            .balance(amount)
            .transactionId(transactionId)
            .build());
        reset(commandGateway);

        saga.handle(TransferCanceledEvent.builder()
            .id(accountId)
            .balance(amount)
            .transactionId(transactionId)
            .build());

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(commandGateway, times(1)).send(captor.capture());
        assertTrue(captor.getValue() instanceof RevertAccountBalanceCommand);
        RevertAccountBalanceCommand command = (RevertAccountBalanceCommand) captor.getValue();
        assertEquals(accountId, command.getId().toHexString());
        assertEquals(amount, command.getAmount());
    }

    @Test
    public void onTransferDepositConcluded_releasesDispatched() {
        startTransfer();
        reset(commandGateway);

        saga.handle(TransferDepositConcludedEvent.builder()
            .id(accountId)
            .balance(amount)
            .transactionId(transactionId)
            .build());

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(commandGateway, times(2)).send(captor.capture());
        List<Object> commands = captor.getAllValues();
        assertTrue(commands.get(0) instanceof ReleaseAccountCommand);
        assertTrue(commands.get(1) instanceof ReleaseAccountCommand);
        assertEquals(accountId, ((ReleaseAccountCommand) commands.get(0)).getId().toHexString());
        assertEquals(destinationId, ((ReleaseAccountCommand) commands.get(1)).getId().toHexString());
    }
}
