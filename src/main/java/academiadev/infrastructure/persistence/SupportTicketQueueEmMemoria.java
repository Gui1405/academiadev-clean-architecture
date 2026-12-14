package academiadev.infrastructure.persistence;

import academiadev.application.repositories.SupportTicketQueue;
import academiadev.domain.entities.SupportTicket;

import java.util.ArrayDeque;
import java.util.Queue;

public class SupportTicketQueueEmMemoria implements SupportTicketQueue {

    private final Queue<SupportTicket> tickets = new ArrayDeque<>();

    @Override
    public void addTicket(SupportTicket ticket) {
        tickets.offer(ticket);
    }

    @Override
    public SupportTicket nextTicket() {
        SupportTicket ticket = tickets.poll();
        if (ticket == null) {
            throw new IllegalStateException("A fila de tickets está vazia.");
        }
        return ticket;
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
