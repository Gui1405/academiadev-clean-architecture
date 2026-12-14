package academiadev.main;

import academiadev.application.repositories.CourseRepository;
import academiadev.application.repositories.EnrollmentRepository;
import academiadev.application.repositories.SupportTicketQueue;
import academiadev.application.repositories.UserRepository;
import academiadev.application.usecases.AbrirTicketUseCase;
import academiadev.application.usecases.AlterarPlanoAlunoUseCase;
import academiadev.application.usecases.AlterarStatusCursoUseCase;
import academiadev.application.usecases.AtenderTicketUseCase;
import academiadev.application.usecases.AtualizarProgressoUseCase;
import academiadev.application.usecases.AutenticarUsuarioUseCase;
import academiadev.application.usecases.CadastrarCursoUseCase;
import academiadev.application.usecases.CadastrarUsuarioUseCase;
import academiadev.application.usecases.CancelarMatriculaUseCase;
import academiadev.application.usecases.ConsultarMatriculasUseCase;
import academiadev.application.usecases.ContarTicketsPendentesUseCase;
import academiadev.application.usecases.GerarRelatorioAlunoComMaisMatriculasUseCase;
import academiadev.application.usecases.GerarRelatorioAlunosPorPlanoUseCase;
import academiadev.application.usecases.GerarRelatorioCursosPorNivelUseCase;
import academiadev.application.usecases.GerarRelatorioInstrutoresAtivosUseCase;
import academiadev.application.usecases.GerarRelatorioMediaProgressoUseCase;
import academiadev.application.usecases.ListarAlunosUseCase;
import academiadev.application.usecases.ListarCatalogoUseCase;
import academiadev.application.usecases.ListarCursosUseCase;
import academiadev.application.usecases.ListarMatriculasUseCase;
import academiadev.application.usecases.MatricularAlunoUseCase;
import academiadev.infrastructure.persistence.CourseRepositoryEmMemoria;
import academiadev.infrastructure.persistence.EnrollmentRepositoryEmMemoria;
import academiadev.infrastructure.persistence.SupportTicketQueueEmMemoria;
import academiadev.infrastructure.persistence.UserRepositoryEmMemoria;
import academiadev.infrastructure.ui.AdminConsoleController;
import academiadev.infrastructure.ui.AlunoConsoleController;
import academiadev.infrastructure.ui.ConsoleController;
import academiadev.infrastructure.ui.ConsoleInput;
import academiadev.infrastructure.ui.ConsoleView;
import academiadev.infrastructure.ui.ExportacaoConsoleController;
import academiadev.infrastructure.ui.GeralConsoleController;
import academiadev.infrastructure.ui.RelatoriosConsoleController;
import academiadev.infrastructure.utils.GenericCsvExporter;

import java.io.PrintStream;
import java.nio.charset.Charset;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        criarAplicacao(new Scanner(System.in, charsetDoConsole()), System.out).run();
    }

    public static ConsoleController criarAplicacao(Scanner scanner, PrintStream out) {
        CourseRepository courseRepository = new CourseRepositoryEmMemoria();
        UserRepository userRepository = new UserRepositoryEmMemoria();
        EnrollmentRepository enrollmentRepository = new EnrollmentRepositoryEmMemoria();
        SupportTicketQueue ticketQueue = new SupportTicketQueueEmMemoria();

        CadastrarCursoUseCase cadastrarCurso = new CadastrarCursoUseCase(courseRepository);
        ListarCatalogoUseCase listarCatalogo = new ListarCatalogoUseCase(courseRepository);
        ListarCursosUseCase listarCursos = new ListarCursosUseCase(courseRepository);
        AlterarStatusCursoUseCase alterarStatusCurso = new AlterarStatusCursoUseCase(userRepository, courseRepository);

        CadastrarUsuarioUseCase cadastrarUsuario = new CadastrarUsuarioUseCase(userRepository);
        AutenticarUsuarioUseCase autenticarUsuario = new AutenticarUsuarioUseCase(userRepository);
        ListarAlunosUseCase listarAlunos = new ListarAlunosUseCase(userRepository);
        AlterarPlanoAlunoUseCase alterarPlanoAluno = new AlterarPlanoAlunoUseCase(userRepository);

        MatricularAlunoUseCase matricularAluno = new MatricularAlunoUseCase(userRepository, courseRepository, enrollmentRepository);
        ConsultarMatriculasUseCase consultarMatriculas = new ConsultarMatriculasUseCase(userRepository, enrollmentRepository);
        AtualizarProgressoUseCase atualizarProgresso = new AtualizarProgressoUseCase(userRepository, courseRepository, enrollmentRepository);
        CancelarMatriculaUseCase cancelarMatricula = new CancelarMatriculaUseCase(userRepository, courseRepository, enrollmentRepository);
        ListarMatriculasUseCase listarMatriculas = new ListarMatriculasUseCase(enrollmentRepository);

        AbrirTicketUseCase abrirTicket = new AbrirTicketUseCase(userRepository, ticketQueue);
        AtenderTicketUseCase atenderTicket = new AtenderTicketUseCase(userRepository, ticketQueue);
        ContarTicketsPendentesUseCase contarTicketsPendentes = new ContarTicketsPendentesUseCase(ticketQueue);

        GerarRelatorioCursosPorNivelUseCase cursosPorNivel = new GerarRelatorioCursosPorNivelUseCase(courseRepository);
        GerarRelatorioInstrutoresAtivosUseCase instrutoresAtivos = new GerarRelatorioInstrutoresAtivosUseCase(courseRepository);
        GerarRelatorioAlunosPorPlanoUseCase alunosPorPlano = new GerarRelatorioAlunosPorPlanoUseCase(userRepository);
        GerarRelatorioMediaProgressoUseCase mediaProgresso = new GerarRelatorioMediaProgressoUseCase(enrollmentRepository);
        GerarRelatorioAlunoComMaisMatriculasUseCase alunoComMaisMatriculas = new GerarRelatorioAlunoComMaisMatriculasUseCase(enrollmentRepository);

        new InitialData(cadastrarCurso, cadastrarUsuario, matricularAluno, atualizarProgresso, abrirTicket).carregar();

        ConsoleView view = new ConsoleView(out);
        ConsoleInput input = new ConsoleInput(scanner, view);
        GeralConsoleController geral = new GeralConsoleController(view, input, listarCatalogo, abrirTicket);
        AlunoConsoleController aluno = new AlunoConsoleController(view, input, geral, listarCatalogo, matricularAluno,
                consultarMatriculas, atualizarProgresso, cancelarMatricula);
        RelatoriosConsoleController relatorios = new RelatoriosConsoleController(view, input, cursosPorNivel,
                instrutoresAtivos, alunosPorPlano, mediaProgresso, alunoComMaisMatriculas, consultarMatriculas);
        ExportacaoConsoleController exportacao = new ExportacaoConsoleController(view, input, new GenericCsvExporter(),
                listarCursos, listarAlunos, listarMatriculas, cursosPorNivel);
        AdminConsoleController admin = new AdminConsoleController(view, input, geral, relatorios, exportacao,
                listarCursos, alterarStatusCurso, listarAlunos, alterarPlanoAluno, atenderTicket, contarTicketsPendentes);

        return new ConsoleController(view, input, autenticarUsuario, admin, aluno, InitialData.USUARIOS_DE_TESTE);
    }

    private static Charset charsetDoConsole() {
        String nome = System.getProperty("stdin.encoding", System.getProperty("stdout.encoding"));
        return nome != null && Charset.isSupported(nome) ? Charset.forName(nome) : Charset.defaultCharset();
    }
}
