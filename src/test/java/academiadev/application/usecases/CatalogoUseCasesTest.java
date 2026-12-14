package academiadev.application.usecases;

import academiadev.application.exceptions.NotFoundException;
import academiadev.domain.entities.Course;
import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;
import academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogoUseCasesTest {

    private final Cenario cenario = new Cenario();

    private static List<String> titulos(List<Course> courses) {
        return courses.stream().map(Course::getTitle).toList();
    }

    @Nested
    class CadastrarCurso {

        private final CadastrarCursoUseCase useCase = new CadastrarCursoUseCase(cenario.courses);

        @Test
        void cadastraCursoComTituloNovo() {
            Course kotlin = Cenario.curso("Kotlin", "Bruno Alves", DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);

            useCase.execute(kotlin);

            assertTrue(cenario.courses.findByTitle("Kotlin").isPresent());
        }

        @Test
        void naoCadastraDoisCursosComOMesmoTitulo() {
            Course repetido = Cenario.curso("Java Básico", "Outra pessoa", DifficultyLevel.ADVANCED, CourseStatus.ACTIVE);

            BusinessException erro = assertThrows(BusinessException.class, () -> useCase.execute(repetido));
            assertEquals("Já existe um curso com o título 'Java Básico'.", erro.getMessage());
            assertEquals("Ana Souza", cenario.courses.findByTitle("Java Básico").orElseThrow().getInstructorName());
        }
    }

    @Nested
    class ListarCatalogo {

        @Test
        void listaSoOsCursosAtivosEmOrdemAlfabetica() {
            List<Course> catalogo = new ListarCatalogoUseCase(cenario.courses).execute();

            assertEquals(List.of("APIs REST com Spring Boot", "Banco de Dados SQL", "Java Básico",
                    "Microsserviços na Prática", "POO com Java"), titulos(catalogo));
        }
    }

    @Nested
    class ListarCursos {

        @Test
        void listaTodosOsCursosInclusiveOsInativos() {
            List<Course> cursos = new ListarCursosUseCase(cenario.courses).execute();

            assertEquals(6, cursos.size());
            assertTrue(cursos.contains(cenario.docker));
        }
    }

    @Nested
    class AlterarStatusCurso {

        private final AlterarStatusCursoUseCase useCase = new AlterarStatusCursoUseCase(cenario.users, cenario.courses);

        @Test
        void adminInativaCursoEOAlteracaoESalva() {
            Course curso = useCase.execute("admin@academiadev.com", "Java Básico", CourseStatus.INACTIVE);

            assertFalse(curso.isActive());
            assertEquals(1, cenario.courses.saves);
        }

        @Test
        void adminReativaCursoInativo() {
            useCase.execute("admin@academiadev.com", "Docker e Kubernetes", CourseStatus.ACTIVE);

            assertTrue(cenario.docker.isActive());
        }

        @Test
        void alunoNaoPodeAlterarStatusDeCurso() {
            BusinessException erro = assertThrows(BusinessException.class,
                    () -> useCase.execute("joao@email.com", "Java Básico", CourseStatus.INACTIVE));

            assertEquals("Apenas administradores podem ativar ou inativar cursos.", erro.getMessage());
            assertTrue(cenario.java.isActive());
        }

        @Test
        void cursoInexistenteLancaNotFound() {
            assertThrows(NotFoundException.class,
                    () -> useCase.execute("admin@academiadev.com", "Cobol Avançado", CourseStatus.INACTIVE));
        }
    }
}
