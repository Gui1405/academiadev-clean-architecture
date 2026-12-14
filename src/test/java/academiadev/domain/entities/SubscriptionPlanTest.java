package academiadev.domain.entities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubscriptionPlanTest {

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 2})
    void basicPermiteMatriculaAbaixoDeTresAtivas(long ativas) {
        assertTrue(new BasicPlan().allowsEnrollment(ativas));
    }

    @ParameterizedTest
    @ValueSource(longs = {3, 4, 10})
    void basicBloqueiaAPartirDeTresAtivas(long ativas) {
        assertFalse(new BasicPlan().allowsEnrollment(ativas));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 3, 1000})
    void premiumNaoTemLimite(long ativas) {
        assertTrue(new PremiumPlan().allowsEnrollment(ativas));
    }

    @Test
    void planosDoMesmoTipoSaoIguais() {
        assertEquals(new BasicPlan(), new BasicPlan());
        assertNotEquals(new BasicPlan(), new PremiumPlan());
        assertEquals("Premium", new PremiumPlan().toString());
    }
}
