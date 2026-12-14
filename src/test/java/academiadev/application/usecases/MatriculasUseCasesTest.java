package academiadev.application.usecases;

import academiadev.application.exceptions.NotFoundException;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.PremiumPlan;
import academiadev.domain.enums.CourseStatus;
import academiadev.domain.exceptions.BusinessException;
import academiadev.domain.exceptions.EnrollmentException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatriculasUseCasesTest {

    private final Cenario cenario = new Cenario();
    private final MatricularAlunoUseCase matricular =
            new MatricularAlunoUseCase(cenario.users, cenario.courses, cenario.enrollments);

    @Nested
    class MatricularAluno {

        @Test
        void matriculaAlunoEmCursoAtivoComProgressoZero() {
            Enrollment matricula = matricular.execute("joao@email.com", "Java Básico");

            assertEquals(0, matricula.getProgress());
            assertTrue(matricula.isActive());
            assertEquals(List.of(matricula), cenario.enrollments.findByStudent(cenario.joao));
        }

        @Test
        void cursoInativoNaoRecebeMatricula() {
            assertThrows(EnrollmentException.class, () -> matricular.execute("joao@email.com", "Docker e Kubernetes"));
            assertTrue(cenario.enrollments.findAll().isEmpty());
        }

        @Test
        void cursoInativadoPeloAdminDeixaDeAceitarMatriculas() {
            new AlterarStatusCursoUseCase(cenario.users, cenario.courses)
                    .execute("admin@academiadev.com", "Java Básico", CourseStatus.INACTIVE);

            assertThrows(EnrollmentException.class, () -> matricular.execute("maria@email.com", "Java Básico"));
        }

        @Test
        void planoBasicNaoPassaDeTresMatriculasAtivas() {
            cenario.matricular(cenario.joao, cenario.java, 0);
            cenario.matricular(cenario.joao, cenario.poo, 0);
            cenario.matricular(cenario.joao, cenario.sql, 0);

            EnrollmentException erro = assertThrows(EnrollmentException.class,
                    () -> matricular.execute("joao@email.com", "APIs REST com Spring Boot"));
            assertTrue(erro.getMessage().contains("no máximo 3 matrículas ativas"));
        }

        @Test
        void mudarParaPremiumLiberaAQuartaMatricula() {
            cenario.matricular(cenario.joao, cenario.java, 0);
            cenario.matricular(cenario.joao, cenario.poo, 0);
            cenario.matricular(cenario.joao, cenario.sql, 0);

            new AlterarPlanoAlunoUseCase(cenario.users).execute("admin@academiadev.com", "joao@email.com", new PremiumPlan());

            assertDoesNotThrow(() -> matricular.execute("joao@email.com", "APIs REST com Spring Boot"));
        }

        @Test
        void naoMatriculaDuasVezesNoMesmoCurso() {
            matricular.execute("maria@email.com", "Java Básico");

            assertThrows(EnrollmentException.class, () -> matricular.execute("maria@email.com", "Java Básico"));
        }

        @Test
        void adminNaoSeMatricula() {
            assertThrows(BusinessException.class, () -> matricular.execute("admin@academiadev.com", "Java Básico"));
        }

        @Test
        void cursoInexistenteLancaNotFound() {
            assertThrows(NotFoundException.class, () -> matricular.execute("joao@email.com", "Cobol"));
        }
    }

    @Nested
    class ConsultarMatriculas {

        @Test
        void mostraSoAsMatriculasAtivasDoAluno() {
            cenario.matricular(cenario.joao, cenario.java, 60);
            Enrollment cancelada = cenario.matricular(cenario.joao, cenario.poo, 10);
            cancelada.cancel();
            cenario.matricular(cenario.maria, cenario.sql, 30);

            List<Enrollment> matriculas = new ConsultarMatriculasUseCase(cenario.users, cenario.enrollments)
                    .execute("joao@email.com");

            assertEquals(List.of("Java Básico (60%)"), matriculas.stream().map(Enrollment::toString).toList());
        }
    }

    @Nested
    class AtualizarProgresso {

        private final AtualizarProgressoUseCase useCase =
                new AtualizarProgressoUseCase(cenario.users, cenario.courses, cenario.enrollments);

        @Test
        void atualizaOProgressoESalva() {
            cenario.matricular(cenario.joao, cenario.java, 0);

            Enrollment matricula = useCase.execute("joao@email.com", "Java Básico", 75);

            assertEquals(75, matricula.getProgress());
            assertEquals(1, cenario.enrollments.saves);
        }

        @Test
        void progressoForaDeZeroACemLancaEnrollmentException() {
            cenario.matricular(cenario.joao, cenario.java, 40);

            assertThrows(EnrollmentException.class, () -> useCase.execute("joao@email.com", "Java Básico", 120));
            assertEquals(0, cenario.enrollments.saves);
        }

        @Test
        void semMatriculaNoCursoLancaNotFound() {
            assertThrows(NotFoundException.class, () -> useCase.execute("joao@email.com", "Java Básico", 10));
        }
    }

    @Nested
    class CancelarMatricula {

        private final CancelarMatriculaUseCase useCase =
                new CancelarMatriculaUseCase(cenario.users, cenario.courses, cenario.enrollments);

        @Test
        void cancelarLiberaVagaNoPlanoBasic() {
            cenario.matricular(cenario.joao, cenario.java, 0);
            cenario.matricular(cenario.joao, cenario.poo, 0);
            cenario.matricular(cenario.joao, cenario.sql, 0);

            Enrollment cancelada = useCase.execute("joao@email.com", "POO com Java");

            assertFalse(cancelada.isActive());
            assertEquals(1, cenario.enrollments.saves);
            assertDoesNotThrow(() -> matricular.execute("joao@email.com", "APIs REST com Spring Boot"));
        }

        @Test
        void naoCancelaMatriculaQueNaoEstaAtiva() {
            cenario.matricular(cenario.joao, cenario.java, 0);
            useCase.execute("joao@email.com", "Java Básico");

            assertThrows(NotFoundException.class, () -> useCase.execute("joao@email.com", "Java Básico"));
        }
    }

    @Nested
    class ListarMatriculas {

        @Test
        void listaAsMatriculasAtivasDeTodosOsAlunos() {
            cenario.matricular(cenario.joao, cenario.java, 10);
            cenario.matricular(cenario.maria, cenario.java, 20);
            cenario.matricular(cenario.maria, cenario.poo, 30).cancel();

            List<Enrollment> matriculas = new ListarMatriculasUseCase(cenario.enrollments).execute();

            assertEquals(2, matriculas.size());
        }
    }
}
