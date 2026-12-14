package academiadev.infrastructure.ui;

import academiadev.application.usecases.GerarRelatorioCursosPorNivelUseCase;
import academiadev.application.usecases.ListarAlunosUseCase;
import academiadev.application.usecases.ListarCursosUseCase;
import academiadev.application.usecases.ListarMatriculasUseCase;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.Student;
import academiadev.domain.enums.DifficultyLevel;
import academiadev.infrastructure.utils.GenericCsvExporter;

import java.util.Arrays;
import java.util.List;

public class ExportacaoConsoleController {

    private final ConsoleView view;
    private final ConsoleInput input;
    private final Menu menu;
    private final GenericCsvExporter exporter;
    private final ListarCursosUseCase listarCursos;
    private final ListarAlunosUseCase listarAlunos;
    private final ListarMatriculasUseCase listarMatriculas;
    private final GerarRelatorioCursosPorNivelUseCase cursosPorNivel;

    public ExportacaoConsoleController(ConsoleView view, ConsoleInput input, GenericCsvExporter exporter,
                                       ListarCursosUseCase listarCursos, ListarAlunosUseCase listarAlunos,
                                       ListarMatriculasUseCase listarMatriculas,
                                       GerarRelatorioCursosPorNivelUseCase cursosPorNivel) {
        this.view = view;
        this.input = input;
        this.menu = new Menu(view, input);
        this.exporter = exporter;
        this.listarCursos = listarCursos;
        this.listarAlunos = listarAlunos;
        this.listarMatriculas = listarMatriculas;
        this.cursosPorNivel = cursosPorNivel;
    }

    void abrir() {
        menu.abrir(() -> "Exportar dados em CSV", List.of(
                new OpcaoDeMenu("Cursos (todos)", () -> exportar(Course.class, listarCursos.execute())),
                new OpcaoDeMenu("Alunos", () -> exportar(Student.class, listarAlunos.execute())),
                new OpcaoDeMenu("Matrículas ativas", () -> exportar(Enrollment.class, listarMatriculas.execute())),
                new OpcaoDeMenu("Cursos de um nível de dificuldade", this::exportarCursosDeUmNivel)
        ), "Voltar");
    }

    private void exportarCursosDeUmNivel() {
        view.titulo("Níveis de dificuldade:");
        DifficultyLevel nivel = input.escolher("Número do nível", List.of(DifficultyLevel.values()), DifficultyLevel::name);
        exportar(Course.class, cursosPorNivel.execute(nivel));
    }

    private void exportar(Class<?> tipo, List<?> dados) {
        view.titulo("Colunas disponíveis em " + tipo.getSimpleName() + ": " + String.join(", ", exporter.availableColumns(tipo)));
        String resposta = input.lerTexto("Colunas desejadas, separadas por vírgula");
        List<String> colunas = Arrays.stream(resposta.split(","))
                .map(String::trim)
                .filter(coluna -> !coluna.isEmpty())
                .toList();
        view.csv(exporter.export(dados, tipo, colunas));
    }
}
