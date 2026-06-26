package com.ultimatesoftware.banking.people.cmd.tests.unit;

import com.ultimatesoftware.banking.people.cmd.exceptions.InvalidPasswordException;
import com.ultimatesoftware.banking.people.cmd.rules.PasswordRulesImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PasswordRulesImplTest {
    private PasswordRulesImpl passwordRules;

    @BeforeEach
    public void setup() {
        passwordRules = new PasswordRulesImpl();
    }

    @Test
    public void givenValidPassword_whenCheckingRules_thenDoesNotThrow() {
        assertDoesNotThrow(() -> passwordRules.passwordMeetsRules("Password1!"));
    }

    @Test
    public void givenTooShortPassword_whenCheckingRules_thenThrows() {
        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class,
            () -> passwordRules.passwordMeetsRules("Pas1!"));
        assertEquals("The password must be at least 8 characters.", exception.getMessage());
    }

    @Test
    public void givenPasswordMissingSpecialCharacter_whenCheckingRules_thenThrows() {
        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class,
            () -> passwordRules.passwordMeetsRules("Password1"));
        assertEquals("The password must contain at least one non alpha-numeric character.",
            exception.getMessage());
    }

    @Test
    public void givenPasswordMissingUpperCase_whenCheckingRules_thenThrows() {
        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class,
            () -> passwordRules.passwordMeetsRules("password1!"));
        assertEquals("The password must be at least one upper-case character.",
            exception.getMessage());
    }

    @Test
    public void givenPasswordMissingLowerCase_whenCheckingRules_thenThrows() {
        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class,
            () -> passwordRules.passwordMeetsRules("PASSWORD1!"));
        assertEquals("The password must be at least one lower-case character.",
            exception.getMessage());
    }
}
