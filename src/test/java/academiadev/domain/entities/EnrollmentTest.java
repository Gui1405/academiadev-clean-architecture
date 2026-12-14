package academiadev.domain.entities;

import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;
import academiadev.domain.exceptions.EnrollmentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnrollmentTest {

    private final Student joao = new Student("João", "joao@email.com", new BasicPlan());
    private final Course java = new Course("Java Básico", "Fundamentos", "Ana Souza", 40, DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
    private final Enrollment enrollment = joao.enrollIn(java, List.of());

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 50, 99, 100})
    void progressoAceitaValoresDeZeroACem(int progresso) {
        enrollment.updateProgress(progresso);

        assertEquals(progresso, enrollment.getProgress());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101, 250})
    void progressoForaDaFaixaELancaEnrollmentException(int progresso) {
        assertThrows(EnrollmentException.class, () -> enrollment.updateProgress(progresso));
        assertEquals(0, enrollment.getProgress());
    }

    @Test
    void cursoConcluidoQuandoChegaACem() {
        enrollment.updateProgress(100);

        assertTrue(enrollment.isCompleted());
    }

    @Test
    void cancelarDeixaAMatriculaInativa() {
        enrollment.cancel();

        assertFalse(enrollment.isActive());
    }

    @Test
    void matriculaCanceladaNaoAceitaProgresso() {
        enrollment.cancel();

        assertThrows(EnrollmentException.class, () -> enrollment.updateProgress(10));
    }

    @Test
    void naoCancelaDuasVezes() {
        enrollment.cancel();

        assertThrows(EnrollmentException.class, enrollment::cancel);
    }

    @Test
    void sabeDeQualAlunoEDeQualCursoEla() {
        assertTrue(enrollment.belongsTo(new Student("Outro nome", "joao@email.com", new BasicPlan())));
        assertTrue(enrollment.isFor(java));
        assertEquals("Java Básico (0%)", enrollment.toString());
    }
}
