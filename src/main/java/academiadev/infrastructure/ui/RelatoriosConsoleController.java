package academiadev.infrastructure.ui;

import academiadev.application.usecases.ConsultarMatriculasUseCase;
import academiadev.application.usecases.GerarRelatorioAlunoComMaisMatriculasUseCase;
import academiadev.application.usecases.GerarRelatorioAlunosPorPlanoUseCase;
import academiadev.application.usecases.GerarRelatorioCursosPorNivelUseCase;
import academiadev.application.usecases.GerarRelatorioInstrutoresAtivosUseCase;
import academiadev.application.usecases.GerarRelatorioMediaProgressoUseCase;
import academiadev.domain.entities.Student;
import academiadev.domain.enums.DifficultyLevel;

import java.util.List;
import java.util.Optional;

public class RelatoriosConsoleController {

    private final ConsoleView view;
    private final ConsoleInput input;
    private final Menu menu;
    private final GerarRelatorioCursosPorNivelUseCase cursosPorNivel;
    private final GerarRelatorioInstrutoresAtivosUseCase instrutoresAtivos;
    private final GerarRelatorioAlunosPorPlanoUseCase alunosPorPlano;
    private final GerarRelatorioMediaProgressoUseCase mediaProgresso;
    private final GerarRelatorioAlunoComMaisMatriculasUseCase alunoComMaisMatriculas;
    private final ConsultarMatriculasUseCase consultarMatriculas;

    public RelatoriosConsoleController(ConsoleView view, ConsoleInput input,
                                       GerarRelatorioCursosPorNivelUseCase cursosPorNivel,
                                       GerarRelatorioInstrutoresAtivosUseCase instrutoresAtivos,
                                       GerarRelatorioAlunosPorPlanoUseCase alunosPorPlano,
                                       GerarRelatorioMediaProgressoUseCase mediaProgresso,
                                       GerarRelatorioAlunoComMaisMatriculasUseCase alunoComMaisMatriculas,
                                       ConsultarMatriculasUseCase consultarMatriculas) {
        this.view = view;
        this.input = input;
        this.menu = new Menu(view, input);
        this.cursosPorNivel = cursosPorNivel;
        this.instrutoresAtivos = instrutoresAtivos;
        this.alunosPorPlano = alunosPorPlano;
        this.mediaProgresso = mediaProgresso;
        this.alunoComMaisMatriculas = alunoComMaisMatriculas;
        this.consultarMatriculas = consultarMatriculas;
    }

    void abrir() {
        menu.abrir(() -> "Relatórios e análises", List.of(
                new OpcaoDeMenu("Cursos por nível de dificuldade", this::mostrarCursosPorNivel),
                new OpcaoDeMenu("Instrutores de cursos ativos", this::mostrarInstrutores),
                new OpcaoDeMenu("Alunos agrupados por plano", this::mostrarAlunosPorPlano),
                new OpcaoDeMenu("Média geral de progresso", this::mostrarMedia),
                new OpcaoDeMenu("Aluno com mais matrículas ativas", this::mostrarAlunoComMaisMatriculas)
        ), "Voltar");
    }

    private void mostrarCursosPorNivel() {
        view.titulo("Níveis de dificuldade:");
        DifficultyLevel nivel = input.escolher("Número do nível", List.of(DifficultyLevel.values()), DifficultyLevel::name);
        view.titulo("Cursos " + nivel + " em ordem alfabética:");
        view.cursos(cursosPorNivel.execute(nivel));
    }

    private void mostrarInstrutores() {
        view.titulo("Instrutores com cursos ativos (sem repetição):");
        view.instrutores(instrutoresAtivos.execute());
    }

    private void mostrarAlunosPorPlano() {
        view.titulo("Alunos por plano de assinatura:");
        view.alunosPorPlano(alunosPorPlano.execute());
    }

    private void mostrarMedia() {
        view.titulo("Todas as matrículas ativas:");
        view.mediaDeProgresso(mediaProgresso.execute());
    }

    private void mostrarAlunoComMaisMatriculas() {
        Optional<Student> aluno = alunoComMaisMatriculas.execute();
        if (aluno.isEmpty()) {
            view.mensagem("Nenhum aluno tem matrícula ativa.");
            return;
        }
        int total = consultarMatriculas.execute(aluno.get().getEmail()).size();
        view.titulo("Aluno com mais matrículas ativas:");
        view.mensagem("  " + aluno.get().getName() + " (" + total + " matrículas ativas)");
    }
}
