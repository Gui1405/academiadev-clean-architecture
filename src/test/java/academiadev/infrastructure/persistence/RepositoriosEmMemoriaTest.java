package academiadev.infrastructure.persistence;

import academiadev.domain.entities.Admin;
import academiadev.domain.entities.BasicPlan;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.PremiumPlan;
import academiadev.domain.entities.Student;
import academiadev.domain.entities.SupportTicket;
import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoriosEmMemoriaTest {

    private final Course java = new Course("Java Básico", "Fundamentos", "Ana Souza", 40, DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
    private final Course poo = new Course("POO com Java", "Objetos", "Ana Souza", 30, DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
    private final Student joao = new Student("João Silva", "joao@email.com", new BasicPlan());
    private final Student maria = new Student("Maria Santos", "maria@email.com", new PremiumPlan());

    @Nested
    class CourseRepository {

        private final CourseRepositoryEmMemoria repository = new CourseRepositoryEmMemoria();

        @Test
        void buscaCursoPeloTitulo() {
            repository.save(java);

            assertEquals(Optional.of(java), repository.findByTitle("Java Básico"));
            assertEquals(Optional.empty(), repository.findByTitle("Cobol"));
        }

        @Test
        void oTituloEAChaveDoMapEntaoNaoSeRepete() {
            repository.save(java);
            repository.save(java);

            assertEquals(List.of(java), repository.findAll());
        }

        @Test
        void findAllDevolveUmaCopiaNaOrdemDeCadastro() {
            repository.save(poo);
            repository.save(java);

            List<Course> todos = repository.findAll();
            todos.clear();

            assertEquals(List.of(poo, java), repository.findAll());
        }
    }

    @Nested
    class UserRepository {

        private final UserRepositoryEmMemoria repository = new UserRepositoryEmMemoria();

        @Test
        void buscaUsuarioPeloEmail() {
            Admin admin = new Admin("Guilherme Costa", "admin@academiadev.com");
            repository.save(admin);
            repository.save(joao);

            assertEquals(Optional.of(admin), repository.findByEmail("admin@academiadev.com"));
            assertEquals(2, repository.findAll().size());
        }
    }

    @Nested
    class EnrollmentRepository {

        private final EnrollmentRepositoryEmMemoria repository = new EnrollmentRepositoryEmMemoria();

        @Test
        void salvarDeNovoAMesmaMatriculaNaoDuplica() {
            Enrollment matricula = joao.enrollIn(java, List.of());

            repository.save(matricula);
            matricula.updateProgress(50);
            repository.save(matricula);

            assertEquals(1, repository.findAll().size());
            assertEquals(50, repository.findAll().get(0).getProgress());
        }

        @Test
        void filtraAsMatriculasDoAluno() {
            Enrollment doJoao = joao.enrollIn(java, List.of());
            repository.save(doJoao);
            repository.save(maria.enrollIn(java, List.of()));
            repository.save(maria.enrollIn(poo, List.of()));

            assertEquals(List.of(doJoao), repository.findByStudent(joao));
            assertEquals(2, repository.findByStudent(maria).size());
        }
    }

    @Nested
    class SupportTicketQueue {

        private final SupportTicketQueueEmMemoria fila = new SupportTicketQueueEmMemoria();

        @Test
        void primeiroQueEntraEOPrimeiroQueSai() {
            SupportTicket primeiro = new SupportTicket("Primeiro", "Mensagem", joao);
            SupportTicket segundo = new SupportTicket("Segundo", "Mensagem", maria);
            fila.addTicket(primeiro);
            fila.addTicket(segundo);

            assertEquals(2, fila.size());
            assertSame(primeiro, fila.nextTicket());
            assertSame(segundo, fila.nextTicket());
            assertTrue(fila.isEmpty());
        }

        @Test
        void filaVaziaNaoTemProximo() {
            assertTrue(fila.isEmpty());
            assertThrows(IllegalStateException.class, fila::nextTicket);
        }

        @Test
        void naoEstaVaziaDepoisDeReceberTicket() {
            fila.addTicket(new SupportTicket("Dúvida", "Mensagem", joao));

            assertFalse(fila.isEmpty());
        }
    }
}
