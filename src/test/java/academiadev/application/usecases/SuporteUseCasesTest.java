package academiadev.application.usecases;

import academiadev.application.exceptions.NotFoundException;
import academiadev.domain.entities.SupportTicket;
import academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuporteUseCasesTest {

    private final Cenario cenario = new Cenario();
    private final AbrirTicketUseCase abrir = new AbrirTicketUseCase(cenario.users, cenario.tickets);
    private final AtenderTicketUseCase atender = new AtenderTicketUseCase(cenario.users, cenario.tickets);

    @Nested
    class AbrirTicket {

        @Test
        void qualquerUsuarioAbreTicket() {
            SupportTicket doAluno = abrir.execute("joao@email.com", "Vídeo travando", "A aula 3 não carrega.");
            SupportTicket doAdmin = abrir.execute("admin@academiadev.com", "Teste", "Conferindo a fila.");

            assertSame(cenario.joao, doAluno.getAuthor());
            assertSame(cenario.admin, doAdmin.getAuthor());
            assertEquals(2, cenario.tickets.size());
        }

        @Test
        void usuarioDesconhecidoNaoAbreTicket() {
            assertThrows(NotFoundException.class, () -> abrir.execute("ninguem@email.com", "Oi", "Mensagem"));
        }

        @Test
        void ticketSemTituloNaoEntraNaFila() {
            assertThrows(BusinessException.class, () -> abrir.execute("joao@email.com", " ", "Mensagem"));
            assertTrue(cenario.tickets.isEmpty());
        }
    }

    @Nested
    class AtenderTicket {

        @Test
        void atendeOsTicketsNaOrdemDeChegada() {
            abrir.execute("joao@email.com", "Primeiro", "Chegou antes.");
            abrir.execute("maria@email.com", "Segundo", "Chegou no meio.");
            abrir.execute("joao@email.com", "Terceiro", "Chegou por último.");

            assertEquals("Primeiro", atender.execute("admin@academiadev.com").orElseThrow().getTitle());
            assertEquals("Segundo", atender.execute("admin@academiadev.com").orElseThrow().getTitle());
            assertEquals("Terceiro", atender.execute("admin@academiadev.com").orElseThrow().getTitle());
        }

        @Test
        void filaVaziaNaoTemTicketParaAtender() {
            assertEquals(Optional.empty(), atender.execute("admin@academiadev.com"));
        }

        @Test
        void alunoNaoAtendeTicketEAFilaFicaIntacta() {
            abrir.execute("maria@email.com", "Certificado", "Não apareceu.");

            BusinessException erro = assertThrows(BusinessException.class, () -> atender.execute("joao@email.com"));
            assertEquals("Apenas administradores podem atender tickets de suporte.", erro.getMessage());
            assertEquals(1, cenario.tickets.size());
        }
    }

    @Nested
    class ContarTicketsPendentes {

        @Test
        void contaOsTicketsQueAindaEstaoNaFila() {
            ContarTicketsPendentesUseCase contar = new ContarTicketsPendentesUseCase(cenario.tickets);
            abrir.execute("joao@email.com", "Um", "Mensagem.");
            abrir.execute("maria@email.com", "Dois", "Mensagem.");
            atender.execute("admin@academiadev.com");

            assertEquals(1, contar.execute());
        }
    }
}
