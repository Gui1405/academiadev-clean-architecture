package academiadev.application.repositories;

import academiadev.domain.entities.SupportTicket;

public interface SupportTicketQueue {

    void addTicket(SupportTicket ticket);

    SupportTicket nextTicket();

    boolean isEmpty();

    int size();
}
