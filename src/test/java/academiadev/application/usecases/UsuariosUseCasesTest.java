package academiadev.application.usecases;

import academiadev.application.exceptions.NotFoundException;
import academiadev.domain.entities.BasicPlan;
import academiadev.domain.entities.PremiumPlan;
import academiadev.domain.entities.Student;
import academiadev.domain.entities.User;
import academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuariosUseCasesTest {

    private final Cenario cenario = new Cenario();

    @Nested
    class CadastrarUsuario {

        private final CadastrarUsuarioUseCase useCase = new CadastrarUsuarioUseCase(cenario.users);

        @Test
        void cadastraUsuarioComEmailNovo() {
            useCase.execute(new Student("Pedro", "pedro@email.com", new BasicPlan()));

            assertTrue(cenario.users.findByEmail("pedro@email.com").isPresent());
        }

        @Test
        void emailRepetidoNaoEntraMesmoComOutraCaixa() {
            Student repetido = new Student("Outro João", "JOAO@email.com", new PremiumPlan());

            assertThrows(BusinessException.class, () -> useCase.execute(repetido));
            assertEquals("João Silva", cenario.users.findByEmail("joao@email.com").orElseThrow().getName());
        }
    }

    @Nested
    class AutenticarUsuario {

        private final AutenticarUsuarioUseCase useCase = new AutenticarUsuarioUseCase(cenario.users);

        @Test
        void encontraUsuarioPeloEmailIgnorandoEspacosEMaiusculas() {
            User usuario = useCase.execute("  JOAO@Email.com ");

            assertSame(cenario.joao, usuario);
        }

        @Test
        void distingueAdminDeAluno() {
            assertTrue(useCase.execute("admin@academiadev.com").isAdmin());
        }

        @Test
        void emailDesconhecidoLancaNotFound() {
            NotFoundException erro = assertThrows(NotFoundException.class, () -> useCase.execute("ninguem@email.com"));

            assertEquals("Nenhum usuário cadastrado com o e-mail 'ninguem@email.com'.", erro.getMessage());
        }
    }

    @Nested
    class ListarAlunos {

        @Test
        void listaSoOsAlunosEmOrdemAlfabetica() {
            cenario.users.save(new Student("Ana Costa", "ana@email.com", new BasicPlan()));

            List<Student> alunos = new ListarAlunosUseCase(cenario.users).execute();

            assertEquals(List.of("Ana Costa", "João Silva", "Maria Santos"), alunos.stream().map(Student::getName).toList());
        }
    }

    @Nested
    class AlterarPlanoAluno {

        private final AlterarPlanoAlunoUseCase useCase = new AlterarPlanoAlunoUseCase(cenario.users);

        @Test
        void adminMudaAlunoDeBasicParaPremium() {
            Student aluno = useCase.execute("admin@academiadev.com", "joao@email.com", new PremiumPlan());

            assertEquals("Premium", aluno.getSubscriptionPlan().getName());
            assertEquals(1, cenario.users.saves);
        }

        @Test
        void alunoNaoPodeMudarPlano() {
            assertThrows(BusinessException.class,
                    () -> useCase.execute("joao@email.com", "joao@email.com", new PremiumPlan()));
            assertEquals("Basic", cenario.joao.getSubscriptionPlan().getName());
        }

        @Test
        void administradorNaoTemPlanoDeAssinatura() {
            BusinessException erro = assertThrows(BusinessException.class,
                    () -> useCase.execute("admin@academiadev.com", "admin@academiadev.com", new PremiumPlan()));

            assertEquals("Guilherme Costa não é aluno(a) da plataforma.", erro.getMessage());
        }
    }
}
