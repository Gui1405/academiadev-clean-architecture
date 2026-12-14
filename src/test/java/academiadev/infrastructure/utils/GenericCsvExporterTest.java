package academiadev.infrastructure.utils;

import academiadev.domain.entities.BasicPlan;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.PremiumPlan;
import academiadev.domain.entities.Student;
import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericCsvExporterTest {

    private final GenericCsvExporter exporter = new GenericCsvExporter();
    private final Course java = new Course("Java Básico", "Fundamentos da linguagem", "Ana Souza", 40, DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
    private final Course docker = new Course("Docker", "Containers", "Paula Reis", 50, DifficultyLevel.INTERMEDIATE, CourseStatus.INACTIVE);

    @Test
    void exportaSoAsColunasEscolhidasNaOrdemEscolhida() {
        String csv = exporter.export(List.of(java, docker), Course.class, List.of("status", "title", "durationInHours"));

        assertEquals("""
                status,title,durationInHours
                ACTIVE,Java Básico,40
                INACTIVE,Docker,50
                """, csv);
    }

    @Test
    void leCamposHerdadosDaSuperclasse() {
        List<Student> alunos = List.of(
                new Student("João Silva", "joao@email.com", new BasicPlan()),
                new Student("Maria Santos", "maria@email.com", new PremiumPlan()));

        String csv = exporter.export(alunos, Student.class, List.of("name", "email", "subscriptionPlan"));

        assertEquals("""
                name,email,subscriptionPlan
                João Silva,joao@email.com,Basic
                Maria Santos,maria@email.com,Premium
                """, csv);
    }

    @Test
    void aceitaONomeDaColunaSemDiferenciarMaiusculas() {
        String csv = exporter.export(List.of(java), Course.class, List.of(" TITLE ", "instructorname"));

        assertEquals("title,instructorName\nJava Básico,Ana Souza\n", csv);
    }

    @Test
    void protegeValoresComVirgulaOuAspas() {
        Course curso = new Course("Spring", "APIs, testes e \"boas práticas\"", "Carlos Lima", 60, DifficultyLevel.ADVANCED, CourseStatus.ACTIVE);

        String csv = exporter.export(List.of(curso), Course.class, List.of("title", "description"));

        assertEquals("title,description\nSpring,\"APIs, testes e \"\"boas práticas\"\"\"\n", csv);
    }

    @Test
    void listaVaziaTemSoOCabecalho() {
        assertEquals("title\n", exporter.export(List.of(), Course.class, List.of("title")));
    }

    @Test
    void colunaInexistenteMostraAsColunasDisponiveis() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> exporter.export(List.of(java), Course.class, List.of("title", "preco")));

        assertTrue(erro.getMessage().startsWith("A coluna 'preco' não existe em Course. Colunas disponíveis: title, description"));
    }

    @Test
    void precisaDePeloMenosUmaColuna() {
        assertThrows(IllegalArgumentException.class, () -> exporter.export(List.of(java), Course.class, List.of()));
    }

    @Test
    void descobreAsColunasPorReflectionSemOsCamposEstaticos() {
        assertEquals(List.of("title", "description", "instructorName", "durationInHours", "difficultyLevel", "status"),
                exporter.availableColumns(Course.class));
        assertEquals(List.of("name", "email", "subscriptionPlan"), exporter.availableColumns(Student.class));
        assertEquals(List.of("student", "course", "progress", "active"), exporter.availableColumns(Enrollment.class));
    }
}
