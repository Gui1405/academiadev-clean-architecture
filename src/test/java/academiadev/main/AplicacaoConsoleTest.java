package academiadev.main;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AplicacaoConsoleTest {

    private String rodar(String... linhas) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        Main.criarAplicacao(new Scanner(String.join("\n", linhas) + "\n"), out).run();
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static void assertNaOrdem(String saida, String... trechos) {
        int posicao = 0;
        for (String trecho : trechos) {
            int encontrado = saida.indexOf(trecho, posicao);
            assertTrue(encontrado >= 0, "Não encontrei, na ordem esperada: " + trecho);
            posicao = encontrado + trecho.length();
        }
    }

    @Test
    void emailDesconhecidoNaoEntra() {
        String saida = rodar("ninguem@email.com", "sair");

        assertTrue(saida.contains("Erro: Nenhum usuário cadastrado com o e-mail 'ninguem@email.com'."));
    }

    @Test
    void alunoBasicNoLimiteCancelaUmCursoEConsegueSeMatricularEmOutro() {
        String saida = rodar("joao@email.com", "1", "1", "4", "2", "1", "1", "2", "0", "sair");

        assertNaOrdem(saida,
                "Olá, João Silva! Você entrou como aluno(a), plano Basic.",
                "Erro: O plano Basic permite no máximo 3 matrículas ativas.",
                "OK: matrícula em 'POO com Java' cancelada.",
                "OK: matrícula feita em 'APIs REST com Spring Boot'. Seu progresso começa em 0%.",
                "Suas matrículas ativas:\n  Java Básico: 60%\n  Banco de Dados SQL: 0%\n  APIs REST com Spring Boot: 0%",
                "Até logo!");
    }

    @Test
    void progressoForaDaFaixaMostraMensagemAmigavel() {
        String saida = rodar("pedro@email.com", "3", "1", "101", "0", "sair");

        assertTrue(saida.contains("Erro: O progresso deve ficar entre 0 e 100%."));
    }

    @Test
    void ticketsSaoAtendidosPorOrdemDeChegada() {
        String saida = rodar(
                "ana@email.com", "6", "Dúvida sobre planos", "Quero saber a diferença.", "0",
                "admin@academiadev.com", "3", "3", "3", "3", "0", "sair");

        assertNaOrdem(saida,
                "Menu do administrador (3 ticket(s) na fila)",
                "Título: Vídeo da aula 3 não carrega",
                "Título: Certificado não gerado",
                "Título: Dúvida sobre planos",
                "A fila de tickets está vazia.");
    }

    @Test
    void cursoInativadoPeloAdminSaiDoCatalogoDoAluno() {
        String saida = rodar(
                "admin@academiadev.com", "1", "5", "2", "0",
                "ana@email.com", "5", "0", "sair");

        assertTrue(saida.contains("OK: o curso 'Java Básico' agora está INACTIVE."));
        String catalogoDaAna = saida.substring(saida.indexOf("Olá, Ana Costa!"));
        assertFalse(catalogoDaAna.contains("Java Básico"));
        assertTrue(catalogoDaAna.contains("POO com Java | BEGINNER | 30h | Ana Souza | ACTIVE"));
    }

    @Test
    void adminMudaPlanoDoAlunoParaPremium() {
        String saida = rodar("admin@academiadev.com", "2", "2", "2", "0", "sair");

        assertTrue(saida.contains("OK: João Silva agora está no plano Premium."));
    }

    @Test
    void relatoriosUsamOsDadosIniciais() {
        String saida = rodar("admin@academiadev.com", "4", "1", "3", "2", "3", "4", "5", "0", "0", "sair");

        assertNaOrdem(saida,
                "Cursos ADVANCED em ordem alfabética:\n  Clean Architecture em Java",
                "  Microsserviços na Prática",
                "Instrutores com cursos ativos (sem repetição):\n  Ana Souza\n  Carlos Lima\n  Paula Reis\n  Rafaela Moura\n",
                "Plano Basic (3):\n    Ana Costa <ana@email.com>\n    João Silva <joao@email.com>\n    Pedro Oliveira <pedro@email.com>\n  Plano Premium (1):",
                "Média geral de progresso: 43,75%",
                "Maria Santos (4 matrículas ativas)");
    }

    @Test
    void exportaCsvSoComAsColunasEscolhidas() {
        String saida = rodar("admin@academiadev.com", "5", "1", "title, status", "3", "student,course,progress", "0", "0", "sair");

        assertTrue(saida.contains("title,status\nAPIs REST com Spring Boot,ACTIVE\nBanco de Dados SQL,ACTIVE\n"));
        assertTrue(saida.contains("Docker e Kubernetes,INACTIVE\n"));
        assertTrue(saida.contains("student,course,progress\nJoão Silva <joao@email.com>,Java Básico,60\n"));
    }

    @Test
    void entradaQueTerminaSemSairEncerraSemErro() {
        String saida = rodar("joao@email.com", "2");

        assertTrue(saida.trim().endsWith("Até logo!"));
    }
}
