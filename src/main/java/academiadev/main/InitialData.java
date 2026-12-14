package academiadev.main;

import academiadev.application.usecases.AbrirTicketUseCase;
import academiadev.application.usecases.AtualizarProgressoUseCase;
import academiadev.application.usecases.CadastrarCursoUseCase;
import academiadev.application.usecases.CadastrarUsuarioUseCase;
import academiadev.application.usecases.MatricularAlunoUseCase;
import academiadev.domain.entities.Admin;
import academiadev.domain.entities.BasicPlan;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.PremiumPlan;
import academiadev.domain.entities.Student;
import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;

import java.util.List;

public class InitialData {

    public static final List<String> USUARIOS_DE_TESTE = List.of(
            "admin@academiadev.com  (Admin)",
            "joao@email.com         (Student, plano Basic, já com 3 matrículas)",
            "maria@email.com        (Student, plano Premium)",
            "pedro@email.com        (Student, plano Basic)",
            "ana@email.com          (Student, plano Basic, sem matrículas)");

    private final CadastrarCursoUseCase cadastrarCurso;
    private final CadastrarUsuarioUseCase cadastrarUsuario;
    private final MatricularAlunoUseCase matricularAluno;
    private final AtualizarProgressoUseCase atualizarProgresso;
    private final AbrirTicketUseCase abrirTicket;

    public InitialData(CadastrarCursoUseCase cadastrarCurso, CadastrarUsuarioUseCase cadastrarUsuario,
                       MatricularAlunoUseCase matricularAluno, AtualizarProgressoUseCase atualizarProgresso,
                       AbrirTicketUseCase abrirTicket) {
        this.cadastrarCurso = cadastrarCurso;
        this.cadastrarUsuario = cadastrarUsuario;
        this.matricularAluno = matricularAluno;
        this.atualizarProgresso = atualizarProgresso;
        this.abrirTicket = abrirTicket;
    }

    public void carregar() {
        cadastrarCursos();
        cadastrarUsuarios();
        matricularAlunos();
        abrirTickets();
    }

    private void cadastrarCursos() {
        curso("Java Básico", "Fundamentos da linguagem Java", "Ana Souza", 40, DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
        curso("POO com Java", "Programação orientada a objetos na prática", "Ana Souza", 30, DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
        curso("Banco de Dados SQL", "Modelagem e consultas com SQL", "Paula Reis", 45, DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
        curso("APIs REST com Spring Boot", "Construção de APIs REST", "Carlos Lima", 60, DifficultyLevel.INTERMEDIATE, CourseStatus.ACTIVE);
        curso("Docker e Kubernetes", "Containers e orquestração", "Paula Reis", 50, DifficultyLevel.INTERMEDIATE, CourseStatus.INACTIVE);
        curso("Kotlin para Android", "Aplicativos Android com Kotlin", "Bruno Alves", 40, DifficultyLevel.INTERMEDIATE, CourseStatus.INACTIVE);
        curso("Microsserviços na Prática", "Arquitetura de microsserviços", "Carlos Lima", 80, DifficultyLevel.ADVANCED, CourseStatus.ACTIVE);
        curso("Clean Architecture em Java", "Camadas, casos de uso e a Regra da Dependência", "Rafaela Moura", 35, DifficultyLevel.ADVANCED, CourseStatus.ACTIVE);
    }

    private void curso(String title, String description, String instructor, int hours, DifficultyLevel level, CourseStatus status) {
        cadastrarCurso.execute(new Course(title, description, instructor, hours, level, status));
    }

    private void cadastrarUsuarios() {
        cadastrarUsuario.execute(new Admin("Guilherme Costa", "admin@academiadev.com"));
        cadastrarUsuario.execute(new Student("João Silva", "joao@email.com", new BasicPlan()));
        cadastrarUsuario.execute(new Student("Maria Santos", "maria@email.com", new PremiumPlan()));
        cadastrarUsuario.execute(new Student("Pedro Oliveira", "pedro@email.com", new BasicPlan()));
        cadastrarUsuario.execute(new Student("Ana Costa", "ana@email.com", new BasicPlan()));
    }

    private void matricularAlunos() {
        matricula("joao@email.com", "Java Básico", 60);
        matricula("joao@email.com", "POO com Java", 25);
        matricula("joao@email.com", "Banco de Dados SQL", 0);
        matricula("maria@email.com", "APIs REST com Spring Boot", 45);
        matricula("maria@email.com", "Microsserviços na Prática", 10);
        matricula("maria@email.com", "Banco de Dados SQL", 80);
        matricula("maria@email.com", "Clean Architecture em Java", 30);
        matricula("pedro@email.com", "Java Básico", 100);
    }

    private void matricula(String email, String courseTitle, int progress) {
        matricularAluno.execute(email, courseTitle);
        atualizarProgresso.execute(email, courseTitle, progress);
    }

    private void abrirTickets() {
        abrirTicket.execute("joao@email.com", "Vídeo da aula 3 não carrega", "O player fica carregando e o vídeo não começa.");
        abrirTicket.execute("maria@email.com", "Certificado não gerado", "Concluí o módulo 1, mas o certificado não apareceu.");
    }
}
