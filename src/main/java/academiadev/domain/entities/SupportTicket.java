package academiadev.domain.entities;

public class SupportTicket {

    private final String title;
    private final String message;
    private final User author;

    public SupportTicket(String title, String message, User author) {
        this.title = Validation.requireText(title, "O ticket precisa de um título.");
        this.message = Validation.requireText(message, "O ticket precisa de uma mensagem.");
        this.author = Validation.requireNonNull(author, "O ticket precisa de um autor.");
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public User getAuthor() {
        return author;
    }

    @Override
    public String toString() {
        return "[" + title + "] " + message + " (aberto por " + author + ")";
    }
}
