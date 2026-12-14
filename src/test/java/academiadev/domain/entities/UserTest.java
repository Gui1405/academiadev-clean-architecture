package academiadev.domain.entities;

import academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    @Test
    void emailEGuardadoSemEspacosEEmMinusculas() {
        Admin admin = new Admin("Guilherme", "  Admin@AcademiaDev.com ");

        assertEquals("admin@academiadev.com", admin.getEmail());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "sem-arroba", "dois@@email.com", "espaco no@email.com", "falta@dominio"})
    void emailInvalidoNaoECadastrado(String email) {
        assertThrows(BusinessException.class, () -> new Admin("Guilherme", email));
    }

    @Test
    void usuariosComOMesmoEmailSaoOMesmoUsuario() {
        User admin = new Admin("Guilherme", "pessoa@email.com");
        User aluno = new Student("Outro nome", "PESSOA@email.com", new BasicPlan());

        assertEquals(admin, aluno);
    }

    @Test
    void somenteAdminTemPermissaoDeAdministrador() {
        User admin = new Admin("Guilherme", "admin@academiadev.com");
        User aluno = new Student("João", "joao@email.com", new BasicPlan());

        assertTrue(admin.isAdmin());
        assertFalse(aluno.isAdmin());
        assertDoesNotThrow(() -> admin.ensureIsAdmin("atender tickets"));
        BusinessException erro = assertThrows(BusinessException.class, () -> aluno.ensureIsAdmin("atender tickets"));
        assertEquals("Apenas administradores podem atender tickets.", erro.getMessage());
    }
}
