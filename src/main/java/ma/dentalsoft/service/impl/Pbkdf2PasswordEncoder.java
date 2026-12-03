package ma.dentalsoft.service.impl;

import ma.dentalsoft.service.api.PasswordEncoder;
import ma.dentalsoft.shared.PasswordHasher;
import org.springframework.stereotype.Component;

/** Adaptateur du hachage PBKDF2WithHmacSHA256 existant vers le contrat PasswordEncoder. */
@Component
public class Pbkdf2PasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        if (rawPassword == null || rawPassword.length() == 0) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas etre vide.");
        }
        char[] chars = rawPassword.toString().toCharArray();
        try {
            return PasswordHasher.hash(chars);
        } finally {
            java.util.Arrays.fill(chars, '\0');
        }
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null || encodedPassword.isBlank()) {
            return false;
        }
        char[] chars = rawPassword.toString().toCharArray();
        try {
            return PasswordHasher.verify(chars, encodedPassword);
        } finally {
            java.util.Arrays.fill(chars, '\0');
        }
    }
}
