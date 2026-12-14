package academiadev.domain.entities;

import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;
import academiadev.domain.exceptions.BusinessException;
import academiadev.domain.exceptions.EnrollmentException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentTest {

    private final Course java = curso("Java Básico", CourseStatus.ACTIVE);
    private final Course poo = curso("POO com Java", CourseStatus.ACTIVE);
    private final Course sql = curso("Banco de Dados SQL", CourseStatus.ACTIVE);
    private final Course apis = curso("APIs REST", CourseStatus.ACTIVE);

    private static Course curso(String title, CourseStatus status) {
        return new Course(title, "Descrição", "Ana Souza", 20, DifficultyLevel.BEGINNER, status);
    }

    private static List<Enrollment> matricular(Student student, Course... courses) {
        List<Enrollment> enrollments = new ArrayList<>();
        for (Course course : courses) {
            enrollments.add(student.enrollIn(course, enrollments));
        }
        return enrollments;
    }

    @Test
    void matriculaComecaAtivaEComProgressoZero() {
        Student joao = new Student("João", "joao@email.com", new BasicPlan());

        Enrollment enrollment = joao.enrollIn(java, List.of());

        assertSame(joao, enrollment.getStudent());
        assertSame(java, enrollment.getCourse());
        assertEquals(0, enrollment.getProgress());
        assertTrue(enrollment.isActive());
    }

    @Test
    void naoMatriculaEmCursoInativo() {
        Student joao = new Student("João", "joao@email.com", new PremiumPlan());
        Course inativo = curso("Docker", CourseStatus.INACTIVE);

        EnrollmentException erro = assertThrows(EnrollmentException.class, () -> joao.enrollIn(inativo, List.of()));
        assertEquals("O curso 'Docker' está inativo e não aceita novas matrículas.", erro.getMessage());
    }

    @Test
    void naoMatriculaDuasVezesNoMesmoCurso() {
        Student joao = new Student("João", "joao@email.com", new PremiumPlan());
        List<Enrollment> atuais = matricular(joao, java);

        assertThrows(EnrollmentException.class, () -> joao.enrollIn(java, atuais));
    }

    @Test
    void planoBasicPermiteNoMaximoTresMatriculasAtivas() {
        Student joao = new Student("João", "joao@email.com", new BasicPlan());
        List<Enrollment> atuais = matricular(joao, java, poo, sql);

        assertFalse(joao.canEnroll(atuais.size()));
        EnrollmentException erro = assertThrows(EnrollmentException.class, () -> joao.enrollIn(apis, atuais));
        assertTrue(erro.getMessage().startsWith("O plano Basic permite no máximo 3 matrículas ativas."));
    }

    @Test
    void matriculaCanceladaLiberaVagaNoPlanoBasic() {
        Student joao = new Student("João", "joao@email.com", new BasicPlan());
        List<Enrollment> atuais = matricular(joao, java, poo, sql);

        atuais.get(0).cancel();

        assertDoesNotThrow(() -> joao.enrollIn(apis, atuais));
    }

    @Test
    void podeVoltarParaUmCursoDepoisDeCancelar() {
        Student joao = new Student("João", "joao@email.com", new BasicPlan());
        List<Enrollment> atuais = matricular(joao, java);
        atuais.get(0).updateProgress(40);
        atuais.get(0).cancel();

        Enrollment nova = joao.enrollIn(java, atuais);

        assertEquals(0, nova.getProgress());
    }

    @Test
    void planoPremiumNaoTemLimiteDeMatriculas() {
        Student maria = new Student("Maria", "maria@email.com", new PremiumPlan());
        List<Enrollment> atuais = matricular(maria, java, poo, sql);

        assertTrue(maria.canEnroll(atuais.size()));
        assertDoesNotThrow(() -> maria.enrollIn(apis, atuais));
    }

    @Test
    void matriculasDeOutroAlunoNaoContamNoLimite() {
        Student joao = new Student("João", "joao@email.com", new BasicPlan());
        Student maria = new Student("Maria", "maria@email.com", new PremiumPlan());
        List<Enrollment> daMaria = matricular(maria, java, poo, sql);

        assertDoesNotThrow(() -> joao.enrollIn(java, daMaria));
    }

    @Test
    void alterarPlanoTrocaORegraDeLimite() {
        Student joao = new Student("João", "joao@email.com", new BasicPlan());

        joao.changePlan(new PremiumPlan());

        assertEquals("Premium", joao.getSubscriptionPlan().getName());
        assertTrue(joao.canEnroll(10));
    }

    @Test
    void naoAlteraParaOPlanoQueOAlunoJaTem() {
        Student joao = new Student("João", "joao@email.com", new BasicPlan());

        assertThrows(BusinessException.class, () -> joao.changePlan(new BasicPlan()));
    }
}
