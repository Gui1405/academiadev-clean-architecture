package academiadev.domain.entities;

import academiadev.domain.exceptions.BusinessException;

import java.util.Locale;
import java.util.regex.Pattern;

public abstract class User {

    private static final Pattern EMAIL_FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final String name;
    private final String email;

    protected User(String name, String email) {
        this.name = Validation.requireText(name, "O usuário precisa de um nome.");
        this.email = normalizeEmail(email);
        if (!EMAIL_FORMAT.matcher(this.email).matches()) {
            throw new BusinessException("E-mail inválido: '" + email + "'.");
        }
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public abstract boolean isAdmin();

    public void ensureIsAdmin(String action) {
        if (!isAdmin()) {
            throw new BusinessException("Apenas administradores podem " + action + ".");
        }
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof User user && email.equals(user.email);
    }

    @Override
    public int hashCode() {
        return email.hashCode();
    }

    @Override
    public String toString() {
        return name + " <" + email + ">";
    }
}
