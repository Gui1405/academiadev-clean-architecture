package academiadev.application.usecases;

import academiadev.domain.entities.BasicPlan;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.Student;
import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RelatoriosUseCasesTest {

    private final Cenario cenario = new Cenario();

    @Nested
    class CursosPorNivel {

        private final GerarRelatorioCursosPorNivelUseCase useCase = new GerarRelatorioCursosPorNivelUseCase(cenario.courses);

        @Test
        void listaOsCursosDoNivelEmOrdemAlfabeticaRespeitandoAcentos() {
            cenario.courses.save(Cenario.curso("Álgebra para Programadores", "Ana Souza", DifficultyLevel.BEGINNER, CourseStatus.ACTIVE));

            List<String> titulos = useCase.execute(DifficultyLevel.BEGINNER).stream().map(Course::getTitle).toList();

            assertEquals(List.of("Álgebra para Programadores", "Banco de Dados SQL", "Java Básico", "POO com Java"), titulos);
        }

        @Test
        void incluiCursosInativosDoNivel() {
            List<String> titulos = useCase.execute(DifficultyLevel.INTERMEDIATE).stream().map(Course::getTitle).toList();

            assertEquals(List.of("APIs REST com Spring Boot", "Docker e Kubernetes"), titulos);
        }
    }

    @Nested
    class InstrutoresAtivos {

        @Test
        void trazCadaInstrutorDeCursoAtivoUmaVezSo() {
            Set<String> instrutores = new GerarRelatorioInstrutoresAtivosUseCase(cenario.courses).execute();

            assertEquals(List.of("Ana Souza", "Carlos Lima", "Paula Reis"), List.copyOf(instrutores));
        }
    }

    @Nested
    class AlunosPorPlano {

        @Test
        void agrupaOsAlunosPeloPlanoDeAssinatura() {
            cenario.users.save(new Student("Ana Costa", "ana@email.com", new BasicPlan()));

            Map<String, List<Student>> porPlano = new GerarRelatorioAlunosPorPlanoUseCase(cenario.users).execute();

            assertEquals(List.of("Basic", "Premium"), List.copyOf(porPlano.keySet()));
            assertEquals(List.of(cenario.users.findByEmail("ana@email.com").orElseThrow(), cenario.joao), porPlano.get("Basic"));
            assertEquals(List.of(cenario.maria), porPlano.get("Premium"));
        }
    }

    @Nested
    class MediaProgresso {

        private final GerarRelatorioMediaProgressoUseCase useCase = new GerarRelatorioMediaProgressoUseCase(cenario.enrollments);

        @Test
        void semMatriculasAMediaEZero() {
            assertEquals(0.0, useCase.execute());
        }

        @Test
        void calculaAMediaDeTodasAsMatriculasAtivas() {
            cenario.matricular(cenario.joao, cenario.java, 60);
            cenario.matricular(cenario.joao, cenario.poo, 20);
            cenario.matricular(cenario.maria, cenario.java, 100);
            cenario.matricular(cenario.maria, cenario.sql, 90).cancel();

            assertEquals(60.0, useCase.execute(), 0.001);
        }
    }

    @Nested
    class AlunoComMaisMatriculas {

        private final GerarRelatorioAlunoComMaisMatriculasUseCase useCase =
                new GerarRelatorioAlunoComMaisMatriculasUseCase(cenario.enrollments);

        @Test
        void semMatriculasNaoHaAluno() {
            assertEquals(Optional.empty(), useCase.execute());
        }

        @Test
        void encontraOAlunoComMaisMatriculasAtivas() {
            cenario.matricular(cenario.joao, cenario.java, 0);
            cenario.matricular(cenario.joao, cenario.poo, 0);
            cenario.matricular(cenario.maria, cenario.java, 0);
            cenario.matricular(cenario.maria, cenario.sql, 0);
            cenario.matricular(cenario.maria, cenario.apis, 0);

            assertEquals(Optional.of(cenario.maria), useCase.execute());
        }

        @Test
        void matriculasCanceladasNaoContam() {
            cenario.matricular(cenario.joao, cenario.java, 0);
            cenario.matricular(cenario.joao, cenario.poo, 0);
            cenario.matricular(cenario.maria, cenario.java, 0);
            cenario.matricular(cenario.maria, cenario.sql, 0).cancel();
            cenario.matricular(cenario.maria, cenario.apis, 0).cancel();

            assertEquals(Optional.of(cenario.joao), useCase.execute());
        }

        @Test
        void noEmpateVenceOPrimeiroEmOrdemAlfabetica() {
            cenario.matricular(cenario.maria, cenario.java, 0);
            cenario.matricular(cenario.joao, cenario.java, 0);

            assertEquals(Optional.of(cenario.joao), useCase.execute());
        }
    }
}
