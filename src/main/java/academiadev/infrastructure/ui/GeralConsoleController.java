package academiadev.infrastructure.ui;

import academiadev.application.usecases.AbrirTicketUseCase;
import academiadev.application.usecases.ListarCatalogoUseCase;
import academiadev.domain.entities.User;

public class GeralConsoleController {

    private final ConsoleView view;
    private final ConsoleInput input;
    private final ListarCatalogoUseCase listarCatalogo;
    private final AbrirTicketUseCase abrirTicket;

    public GeralConsoleController(ConsoleView view, ConsoleInput input, ListarCatalogoUseCase listarCatalogo,
                                  AbrirTicketUseCase abrirTicket) {
        this.view = view;
        this.input = input;
        this.listarCatalogo = listarCatalogo;
        this.abrirTicket = abrirTicket;
    }

    void mostrarCatalogo() {
        view.titulo("Catálogo de cursos ativos:");
        view.cursos(listarCatalogo.execute());
    }

    void abrirTicket(User usuario) {
        String titulo = input.lerTexto("Título do ticket");
        String mensagem = input.lerTexto("Mensagem");
        abrirTicket.execute(usuario.getEmail(), titulo, mensagem);
        view.sucesso("ticket aberto. Ele entrou no fim da fila e será atendido por ordem de chegada.");
    }
}
