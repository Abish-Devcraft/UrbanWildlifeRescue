
package tests;

import model.Reporter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    private Reporter createReporter() {
        return new Reporter(
                "R001",
                "John Smith",
                "0771234567",
                "john@example.com",
                "Public"
        );
    }

    @Test
    void testValidPersonCreation() {
        Reporter reporter = createReporter();

        assertEquals("R001", reporter.getPersonId());
        assertEquals("John Smith", reporter.getName());
        assertEquals("0771234567", reporter.getContactNumber());
        assertEquals("john@example.com", reporter.getEmail());
    }

    @Test
    void testEmptyPersonIdRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                new Reporter("", "John", "0771234567",
                        "john@example.com", "Public")
        );
    }

    @Test
    void testEmptyNameRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                new Reporter("R001", "", "0771234567",
                        "john@example.com", "Public")
        );
    }

    @Test
    void testInvalidContactRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                new Reporter("R001", "John", "abc",
                        "john@example.com", "Public")
        );
    }

    @Test
    void testInvalidEmailRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                new Reporter("R001", "John", "0771234567",
                        "invalid-email", "Public")
        );
    }

    @Test
    void testValidContactUpdate() {
        Reporter reporter = createReporter();

        reporter.setContactNumber("0712345678");

        assertEquals("0712345678", reporter.getContactNumber());
    }

    @Test
    void testInvalidContactUpdateRejected() {
        Reporter reporter = createReporter();

        assertThrows(IllegalArgumentException.class, () ->
                reporter.setContactNumber("invalid")
        );
    }

    @Test
    void testValidEmailUpdate() {
        Reporter reporter = createReporter();

        reporter.setEmail("new@example.com");

        assertEquals("new@example.com", reporter.getEmail());
    }

    @Test
    void testInvalidEmailUpdateRejected() {
        Reporter reporter = createReporter();

        assertThrows(IllegalArgumentException.class, () ->
                reporter.setEmail("wrong-email")
        );
    }

    // Username tests

    @Test
    void testSetValidUsername() {
        Reporter reporter = createReporter();

        reporter.setUsername("john123");

        assertEquals("john123", reporter.getUsername());
    }

    @Test
    void testUsernameIsTrimmed() {
        Reporter reporter = createReporter();

        reporter.setUsername(" john123 ");

        assertEquals("john123", reporter.getUsername());
    }

    @Test
    void testEmptyUsernameRejected() {
        Reporter reporter = createReporter();

        assertThrows(IllegalArgumentException.class, () ->
                reporter.setUsername("")
        );
    }

    @Test
    void testNullUsernameRejected() {
        Reporter reporter = createReporter();

        assertThrows(IllegalArgumentException.class, () ->
                reporter.setUsername(null)
        );
    }

    // Password tests

    @Test
    void testSetValidPassword() {
        Reporter reporter = createReporter();

        reporter.setPassword("test123");

        assertEquals("test123", reporter.getPassword());
    }

    @Test
    void testEmptyPasswordRejected() {
        Reporter reporter = createReporter();

        assertThrows(IllegalArgumentException.class, () ->
                reporter.setPassword("")
        );
    }

    @Test
    void testNullPasswordRejected() {
        Reporter reporter = createReporter();

        assertThrows(IllegalArgumentException.class, () ->
                reporter.setPassword(null)
        );
    }

    @Test
    void testPasswordIsHashed() {
        Reporter reporter = createReporter();

        reporter.setPassword("test123");

        assertNotNull(reporter.getPasswordHash());
        assertNotEquals("test123", reporter.getPasswordHash());
        assertTrue(reporter.getPasswordHash().startsWith("PBKDF2$"));
    }

    @Test
    void testCorrectPasswordVerification() {
        Reporter reporter = createReporter();

        reporter.setPassword("test123");

        assertTrue(reporter.verifyPassword("test123"));
    }

    @Test
    void testIncorrectPasswordVerification() {
        Reporter reporter = createReporter();

        reporter.setPassword("test123");

        assertFalse(reporter.verifyPassword("wrong123"));
    }

    @Test
    void testPasswordVerificationWithNull() {
        Reporter reporter = createReporter();

        reporter.setPassword("test123");

        assertFalse(reporter.verifyPassword(null));
    }

    @Test
    void testPasswordHashChangesWhenPasswordChanges() {
        Reporter reporter = createReporter();

        reporter.setPassword("test123");
        String firstHash = reporter.getPasswordHash();

        reporter.setPassword("newPassword123");
        String secondHash = reporter.getPasswordHash();

        assertNotEquals(firstHash, secondHash);
        assertTrue(reporter.verifyPassword("newPassword123"));
        assertFalse(reporter.verifyPassword("test123"));
    }

    @Test
    void testPasswordHashCanBeRestored() {
        Reporter original = createReporter();

        original.setPassword("test123");

        String savedHash = original.getPasswordHash();

        Reporter restored = createReporter();
        restored.setPasswordHash(savedHash);

        assertTrue(restored.verifyPassword("test123"));
        assertFalse(restored.verifyPassword("wrong123"));
        assertNull(restored.getPassword());
    }

    @Test
    void testInvalidPasswordHashRejected() {
        Reporter reporter = createReporter();

        assertThrows(IllegalArgumentException.class, () ->
                reporter.setPasswordHash("invalid-hash")
        );
    }

    @Test
    void testPasswordVerificationWithoutPasswordReturnsFalse() {
        Reporter reporter = createReporter();

        assertFalse(reporter.verifyPassword("test123"));
    }
}
