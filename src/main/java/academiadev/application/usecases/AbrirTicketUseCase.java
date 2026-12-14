package academiadev.application.usecases;

import academiadev.application.repositories.SupportTicketQueue;
import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.SupportTicket;
import academiadev.domain.entities.User;

public class AbrirTicketUseCase {

    private final UserRepository userRepository;
    private final SupportTicketQueue ticketQueue;

    public AbrirTicketUseCase(UserRepository userRepository, SupportTicketQueue ticketQueue) {
        this.userRepository = userRepository;
        this.ticketQueue = ticketQueue;
    }

    public SupportTicket execute(String authorEmail, String title, String message) {
        User author = Buscas.usuario(userRepository, authorEmail);
        SupportTicket ticket = new SupportTicket(title, message, author);
        ticketQueue.addTicket(ticket);
        return ticket;
    }
}
