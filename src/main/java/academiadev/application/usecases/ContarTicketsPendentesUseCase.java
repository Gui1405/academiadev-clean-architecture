package academiadev.application.usecases;

import academiadev.application.repositories.SupportTicketQueue;

public class ContarTicketsPendentesUseCase {

    private final SupportTicketQueue ticketQueue;

    public ContarTicketsPendentesUseCase(SupportTicketQueue ticketQueue) {
        this.ticketQueue = ticketQueue;
    }

    public int execute() {
        return ticketQueue.size();
    }
}
