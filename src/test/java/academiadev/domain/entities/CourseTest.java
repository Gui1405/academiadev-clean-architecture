package academiadev.domain.entities;

import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;
import academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseTest {

    private Course javaBasico(CourseStatus status) {
        return new Course("Java Básico", "Fundamentos da linguagem", "Ana Souza", 40, DifficultyLevel.BEGINNER, status);
    }

    @Test
    void cursoComStatusActiveEstaAtivo() {
        assertTrue(javaBasico(CourseStatus.ACTIVE).isActive());
        assertFalse(javaBasico(CourseStatus.INACTIVE).isActive());
    }

    @Test
    void inativarCursoAtivoMudaOStatus() {
        Course course = javaBasico(CourseStatus.ACTIVE);

        course.changeStatus(CourseStatus.INACTIVE);

        assertEquals(CourseStatus.INACTIVE, course.getStatus());
        assertFalse(course.isActive());
    }

    @Test
    void naoMudaParaOStatusQueOCursoJaTem() {
        Course course = javaBasico(CourseStatus.ACTIVE);

        assertThrows(BusinessException.class, () -> course.changeStatus(CourseStatus.ACTIVE));
    }

    @Test
    void tituloEObrigatorio() {
        assertThrows(BusinessException.class,
                () -> new Course("  ", "Descrição", "Ana Souza", 10, DifficultyLevel.BEGINNER, CourseStatus.ACTIVE));
    }

    @Test
    void cargaHorariaPrecisaSerPositiva() {
        assertThrows(BusinessException.class,
                () -> new Course("Java", "Descrição", "Ana Souza", 0, DifficultyLevel.BEGINNER, CourseStatus.ACTIVE));
    }

    @Test
    void cursosComOMesmoTituloSaoOMesmoCurso() {
        Course outro = new Course("Java Básico", "Outra descrição", "Carlos Lima", 10, DifficultyLevel.ADVANCED, CourseStatus.INACTIVE);

        assertEquals(javaBasico(CourseStatus.ACTIVE), outro);
    }
}
