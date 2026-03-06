import static org.junit.Assert.*;

import org.junit.Test;

public class PasswordHasherTest {

    @Test
    public void hashVerifiesTheSamePassword() {
        String hash = PasswordHasher.hash("secret1");
        assertTrue(PasswordHasher.isHashed(hash));
        assertTrue(PasswordHasher.verify("secret1", hash));
    }

    @Test
    public void hashRejectsAWrongPassword() {
        String hash = PasswordHasher.hash("secret1");
        assertFalse(PasswordHasher.verify("secret2", hash));
        assertFalse(PasswordHasher.verify(null, hash));
    }

    @Test
    public void samePasswordGetsADifferentSaltEachTime() {
        assertNotEquals(PasswordHasher.hash("secret1"), PasswordHasher.hash("secret1"));
    }

    @Test
    public void hashFitsTheOldPasswordColumn() {
        assertTrue(PasswordHasher.hash("a long password with spaces").length() <= 100);
    }

    @Test
    public void plainTextIsNotTreatedAsAHash() {
        assertFalse(PasswordHasher.isHashed("secret1"));
        assertFalse(PasswordHasher.isHashed(null));
        assertFalse(PasswordHasher.verify("secret1", "secret1"));
    }

    @Test
    public void corruptedHashDoesNotThrow() {
        assertFalse(PasswordHasher.verify("secret1", "pbkdf2$abc$%%%$%%%"));
    }
}
