package academiadev.domain.entities;

import academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SupportTicketTest {

    private final User joao = new Student("João", "joao@email.com", new BasicPlan());

    @Test
    void ticketGuardaTituloMensagemEAutor() {
        SupportTicket ticket = new SupportTicket(" Vídeo travando ", "A aula 3 não carrega.", joao);

        assertEquals("Vídeo travando", ticket.getTitle());
        assertEquals("A aula 3 não carrega.", ticket.getMessage());
        assertEquals(joao, ticket.getAuthor());
    }

    @Test
    void tituloEMensagemSaoObrigatorios() {
        assertThrows(BusinessException.class, () -> new SupportTicket("", "Mensagem", joao));
        assertThrows(BusinessException.class, () -> new SupportTicket("Título", "   ", joao));
        assertThrows(BusinessException.class, () -> new SupportTicket("Título", "Mensagem", null));
    }
}
