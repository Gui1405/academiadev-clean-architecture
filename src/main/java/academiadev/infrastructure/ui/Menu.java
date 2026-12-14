package academiadev.infrastructure.ui;

import academiadev.domain.exceptions.BusinessException;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

class Menu {

    private final ConsoleView view;
    private final ConsoleInput input;

    Menu(ConsoleView view, ConsoleInput input) {
        this.view = view;
        this.input = input;
    }

    void abrir(Supplier<String> titulo, List<OpcaoDeMenu> opcoes, String rotuloSair) {
        while (true) {
            view.menu(titulo.get(), opcoes.stream().map(OpcaoDeMenu::rotulo).toList(), rotuloSair);
            String escolha = input.lerTexto("Opção");
            if (escolha.equals("0")) {
                return;
            }
            Optional<OpcaoDeMenu> opcao = buscar(escolha, opcoes);
            if (opcao.isEmpty()) {
                view.erro("opção inválida.");
                continue;
            }
            executar(opcao.get().acao());
        }
    }

    private Optional<OpcaoDeMenu> buscar(String escolha, List<OpcaoDeMenu> opcoes) {
        try {
            int numero = Integer.parseInt(escolha);
            return numero >= 1 && numero <= opcoes.size() ? Optional.of(opcoes.get(numero - 1)) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (BusinessException | IllegalArgumentException e) {
            view.erro(e.getMessage());
        }
    }
}
