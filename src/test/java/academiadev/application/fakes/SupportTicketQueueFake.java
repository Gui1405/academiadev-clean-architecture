package academiadev.application.fakes;

import academiadev.application.repositories.SupportTicketQueue;
import academiadev.domain.entities.SupportTicket;

import java.util.LinkedList;

public class SupportTicketQueueFake implements SupportTicketQueue {

    private final LinkedList<SupportTicket> tickets = new LinkedList<>();

    @Override
    public void addTicket(SupportTicket ticket) {
        tickets.addLast(ticket);
    }

    @Override
    public SupportTicket nextTicket() {
        return tickets.removeFirst();
    }

    @Override
    public boolean isEmpty() {
        return tickets.isEmpty();
    }

    @Override
    public int size() {
        return tickets.size();
    }
}
