package academiadev.application.usecases;

import academiadev.application.repositories.SupportTicketQueue;
import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.SupportTicket;

import java.util.Optional;

public class AtenderTicketUseCase {

    private final UserRepository userRepository;
    private final SupportTicketQueue ticketQueue;

    public AtenderTicketUseCase(UserRepository userRepository, SupportTicketQueue ticketQueue) {
        this.userRepository = userRepository;
        this.ticketQueue = ticketQueue;
    }

    public Optional<SupportTicket> execute(String adminEmail) {
        Buscas.usuario(userRepository, adminEmail).ensureIsAdmin("atender tickets de suporte");
        if (ticketQueue.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(ticketQueue.nextTicket());
    }
}
