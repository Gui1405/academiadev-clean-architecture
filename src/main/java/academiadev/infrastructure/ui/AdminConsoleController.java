package academiadev.infrastructure.ui;

import academiadev.application.usecases.AlterarPlanoAlunoUseCase;
import academiadev.application.usecases.AlterarStatusCursoUseCase;
import academiadev.application.usecases.AtenderTicketUseCase;
import academiadev.application.usecases.ContarTicketsPendentesUseCase;
import academiadev.application.usecases.ListarAlunosUseCase;
import academiadev.application.usecases.ListarCursosUseCase;
import academiadev.domain.entities.BasicPlan;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.PremiumPlan;
import academiadev.domain.entities.Student;
import academiadev.domain.entities.SubscriptionPlan;
import academiadev.domain.entities.SupportTicket;
import academiadev.domain.entities.User;
import academiadev.domain.enums.CourseStatus;

import java.util.List;
import java.util.Optional;

public class AdminConsoleController {

    private final ConsoleView view;
    private final ConsoleInput input;
    private final Menu menu;
    private final GeralConsoleController geral;
    private final RelatoriosConsoleController relatorios;
    private final ExportacaoConsoleController exportacao;
    private final ListarCursosUseCase listarCursos;
    private final AlterarStatusCursoUseCase alterarStatusCurso;
    private final ListarAlunosUseCase listarAlunos;
    private final AlterarPlanoAlunoUseCase alterarPlanoAluno;
    private final AtenderTicketUseCase atenderTicket;
    private final ContarTicketsPendentesUseCase contarTicketsPendentes;

    public AdminConsoleController(ConsoleView view, ConsoleInput input, GeralConsoleController geral,
                                  RelatoriosConsoleController relatorios, ExportacaoConsoleController exportacao,
                                  ListarCursosUseCase listarCursos, AlterarStatusCursoUseCase alterarStatusCurso,
                                  ListarAlunosUseCase listarAlunos, AlterarPlanoAlunoUseCase alterarPlanoAluno,
                                  AtenderTicketUseCase atenderTicket,
                                  ContarTicketsPendentesUseCase contarTicketsPendentes) {
        this.view = view;
        this.input = input;
        this.menu = new Menu(view, input);
        this.geral = geral;
        this.relatorios = relatorios;
        this.exportacao = exportacao;
        this.listarCursos = listarCursos;
        this.alterarStatusCurso = alterarStatusCurso;
        this.listarAlunos = listarAlunos;
        this.alterarPlanoAluno = alterarPlanoAluno;
        this.atenderTicket = atenderTicket;
        this.contarTicketsPendentes = contarTicketsPendentes;
    }

    void abrir(User admin) {
        menu.abrir(() -> "Menu do administrador (" + contarTicketsPendentes.execute() + " ticket(s) na fila)", List.of(
                new OpcaoDeMenu("Ativar ou inativar curso", () -> alterarStatus(admin)),
                new OpcaoDeMenu("Alterar plano de aluno", () -> alterarPlano(admin)),
                new OpcaoDeMenu("Atender próximo ticket de suporte", () -> atender(admin)),
                new OpcaoDeMenu("Relatórios e análises", relatorios::abrir),
                new OpcaoDeMenu("Exportar dados em CSV", exportacao::abrir),
                new OpcaoDeMenu("Consultar catálogo de cursos", geral::mostrarCatalogo),
                new OpcaoDeMenu("Abrir ticket de suporte", () -> geral.abrirTicket(admin))
        ), "Sair da conta");
    }

    private void alterarStatus(User admin) {
        view.titulo("Cursos cadastrados:");
        Course curso = input.escolher("Número do curso", listarCursos.execute(), view::descreverCurso);
        view.titulo("Novo status:");
        CourseStatus status = input.escolher("Número do status", List.of(CourseStatus.values()), CourseStatus::name);
        alterarStatusCurso.execute(admin.getEmail(), curso.getTitle(), status);
        view.sucesso("o curso '" + curso.getTitle() + "' agora está " + status + ".");
    }

    private void alterarPlano(User admin) {
        view.titulo("Alunos:");
        Student aluno = input.escolher("Número do aluno", listarAlunos.execute(), view::descreverAluno);
        view.titulo("Novo plano:");
        SubscriptionPlan plano = input.escolher("Número do plano", List.<SubscriptionPlan>of(new BasicPlan(), new PremiumPlan()),
                opcao -> opcao.getName() + " (" + opcao.describeLimit() + ")");
        alterarPlanoAluno.execute(admin.getEmail(), aluno.getEmail(), plano);
        view.sucesso(aluno.getName() + " agora está no plano " + plano.getName() + ".");
    }

    private void atender(User admin) {
        Optional<SupportTicket> ticket = atenderTicket.execute(admin.getEmail());
        if (ticket.isEmpty()) {
            view.mensagem("A fila de tickets está vazia.");
            return;
        }
        view.titulo("Ticket atendido (o mais antigo da fila):");
        view.ticket(ticket.get());
    }
}
