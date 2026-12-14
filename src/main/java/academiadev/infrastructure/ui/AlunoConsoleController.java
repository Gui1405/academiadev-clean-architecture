package academiadev.infrastructure.ui;

import academiadev.application.usecases.AtualizarProgressoUseCase;
import academiadev.application.usecases.CancelarMatriculaUseCase;
import academiadev.application.usecases.ConsultarMatriculasUseCase;
import academiadev.application.usecases.ListarCatalogoUseCase;
import academiadev.application.usecases.MatricularAlunoUseCase;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.User;

import java.util.List;
import java.util.Optional;

public class AlunoConsoleController {

    private final ConsoleView view;
    private final ConsoleInput input;
    private final Menu menu;
    private final GeralConsoleController geral;
    private final ListarCatalogoUseCase listarCatalogo;
    private final MatricularAlunoUseCase matricularAluno;
    private final ConsultarMatriculasUseCase consultarMatriculas;
    private final AtualizarProgressoUseCase atualizarProgresso;
    private final CancelarMatriculaUseCase cancelarMatricula;

    public AlunoConsoleController(ConsoleView view, ConsoleInput input, GeralConsoleController geral,
                                  ListarCatalogoUseCase listarCatalogo, MatricularAlunoUseCase matricularAluno,
                                  ConsultarMatriculasUseCase consultarMatriculas,
                                  AtualizarProgressoUseCase atualizarProgresso,
                                  CancelarMatriculaUseCase cancelarMatricula) {
        this.view = view;
        this.input = input;
        this.menu = new Menu(view, input);
        this.geral = geral;
        this.listarCatalogo = listarCatalogo;
        this.matricularAluno = matricularAluno;
        this.consultarMatriculas = consultarMatriculas;
        this.atualizarProgresso = atualizarProgresso;
        this.cancelarMatricula = cancelarMatricula;
    }

    void abrir(User aluno) {
        menu.abrir(() -> "Menu do aluno", List.of(
                new OpcaoDeMenu("Matricular-se em curso", () -> matricular(aluno)),
                new OpcaoDeMenu("Consultar minhas matrículas", () -> consultar(aluno)),
                new OpcaoDeMenu("Atualizar progresso", () -> atualizar(aluno)),
                new OpcaoDeMenu("Cancelar matrícula", () -> cancelar(aluno)),
                new OpcaoDeMenu("Consultar catálogo de cursos", geral::mostrarCatalogo),
                new OpcaoDeMenu("Abrir ticket de suporte", () -> geral.abrirTicket(aluno))
        ), "Sair da conta");
    }

    private void matricular(User aluno) {
        view.titulo("Cursos disponíveis para matrícula:");
        Course curso = input.escolher("Número do curso", listarCatalogo.execute(), view::descreverCurso);
        matricularAluno.execute(aluno.getEmail(), curso.getTitle());
        view.sucesso("matrícula feita em '" + curso.getTitle() + "'. Seu progresso começa em 0%.");
    }

    private void consultar(User aluno) {
        view.titulo("Suas matrículas ativas:");
        view.matriculas(consultarMatriculas.execute(aluno.getEmail()));
    }

    private void atualizar(User aluno) {
        Optional<Enrollment> matricula = escolherMatricula(aluno, "Qual matrícula vai ter o progresso atualizado?");
        if (matricula.isEmpty()) {
            return;
        }
        int progresso = input.lerInteiro("Novo progresso (0 a 100)");
        String titulo = matricula.get().getCourse().getTitle();
        atualizarProgresso.execute(aluno.getEmail(), titulo, progresso);
        view.sucesso("progresso em '" + titulo + "' atualizado para " + progresso + "%.");
    }

    private void cancelar(User aluno) {
        Optional<Enrollment> matricula = escolherMatricula(aluno, "Qual matrícula você quer cancelar?");
        if (matricula.isEmpty()) {
            return;
        }
        String titulo = matricula.get().getCourse().getTitle();
        cancelarMatricula.execute(aluno.getEmail(), titulo);
        view.sucesso("matrícula em '" + titulo + "' cancelada.");
    }

    private Optional<Enrollment> escolherMatricula(User aluno, String pergunta) {
        List<Enrollment> matriculas = consultarMatriculas.execute(aluno.getEmail());
        if (matriculas.isEmpty()) {
            view.mensagem("Você não tem matrículas ativas.");
            return Optional.empty();
        }
        view.titulo(pergunta);
        return Optional.of(input.escolher("Número da matrícula", matriculas, view::descreverMatricula));
    }
}
