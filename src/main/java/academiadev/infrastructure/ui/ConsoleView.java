package academiadev.infrastructure.ui;

import academiadev.domain.entities.Course;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.Student;
import academiadev.domain.entities.SupportTicket;
import academiadev.domain.entities.User;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ConsoleView {

    private final PrintStream out;

    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    void cabecalho(List<String> usuariosDeTeste) {
        out.println("==============================================");
        out.println("  AcademiaDev: plataforma de cursos online");
        out.println("==============================================");
        out.println("Entre só com o e-mail. Usuários de teste:");
        usuariosDeTeste.forEach(usuario -> out.println("  " + usuario));
    }

    void boasVindas(User user) {
        String perfil = user instanceof Student student
                ? "aluno(a), plano " + student.getSubscriptionPlan().getName()
                : "administrador(a)";
        out.println();
        out.println("Olá, " + user.getName() + "! Você entrou como " + perfil + ".");
    }

    void menu(String titulo, List<String> opcoes, String rotuloSair) {
        out.println();
        out.println("== " + titulo + " ==");
        for (int i = 0; i < opcoes.size(); i++) {
            out.println(" " + (i + 1) + ". " + opcoes.get(i));
        }
        out.println(" 0. " + rotuloSair);
    }

    void pergunta(String rotulo) {
        out.print(rotulo + ": ");
        out.flush();
    }

    void titulo(String titulo) {
        out.println();
        out.println(titulo);
    }

    void mensagem(String texto) {
        out.println(texto);
    }

    void sucesso(String texto) {
        out.println("OK: " + texto);
    }

    void erro(String texto) {
        out.println("Erro: " + texto);
    }

    void listaNumerada(List<String> itens) {
        for (int i = 0; i < itens.size(); i++) {
            out.println("  [" + (i + 1) + "] " + itens.get(i));
        }
    }

    void cursos(List<Course> cursos) {
        if (cursos.isEmpty()) {
            out.println("  Nenhum curso encontrado.");
        }
        cursos.forEach(curso -> out.println("  " + descreverCurso(curso)));
    }

    void matriculas(List<Enrollment> matriculas) {
        if (matriculas.isEmpty()) {
            out.println("  Nenhuma matrícula ativa.");
        }
        matriculas.forEach(matricula -> out.println("  " + descreverMatricula(matricula)));
    }

    void instrutores(Set<String> instrutores) {
        instrutores.forEach(instrutor -> out.println("  " + instrutor));
    }

    void alunosPorPlano(Map<String, List<Student>> alunosPorPlano) {
        alunosPorPlano.forEach((plano, alunos) -> {
            out.println("  Plano " + plano + " (" + alunos.size() + "):");
            alunos.forEach(aluno -> out.println("    " + aluno.getName() + " <" + aluno.getEmail() + ">"));
        });
    }

    void mediaDeProgresso(double media) {
        out.println(String.format(Locale.forLanguageTag("pt-BR"), "  Média geral de progresso: %.2f%%", media));
    }

    void ticket(SupportTicket ticket) {
        out.println("  Título: " + ticket.getTitle());
        out.println("  Mensagem: " + ticket.getMessage());
        out.println("  Aberto por: " + ticket.getAuthor());
    }

    void csv(String csv) {
        out.println();
        out.print(csv);
    }

    void despedida() {
        out.println();
        out.println("Até logo!");
    }

    String descreverCurso(Course curso) {
        return curso.getTitle() + " | " + curso.getDifficultyLevel() + " | " + curso.getDurationInHours() + "h | "
                + curso.getInstructorName() + " | " + curso.getStatus();
    }

    String descreverMatricula(Enrollment matricula) {
        return matricula.getCourse().getTitle() + ": " + matricula.getProgress() + "%"
                + (matricula.isCompleted() ? " (concluído)" : "");
    }

    String descreverAluno(Student aluno) {
        return aluno.getName() + " <" + aluno.getEmail() + "> | plano " + aluno.getSubscriptionPlan().getName();
    }
}
