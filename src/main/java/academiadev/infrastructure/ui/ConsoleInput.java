package academiadev.infrastructure.ui;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class ConsoleInput {

    private final Scanner scanner;
    private final ConsoleView view;

    public ConsoleInput(Scanner scanner, ConsoleView view) {
        this.scanner = scanner;
        this.view = view;
    }

    String lerTexto(String rotulo) {
        view.pergunta(rotulo);
        if (!scanner.hasNextLine()) {
            throw new EntradaEncerradaException();
        }
        return scanner.nextLine().trim();
    }

    int lerInteiro(String rotulo) {
        String texto = lerTexto(rotulo);
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("digite um número inteiro (você digitou '" + texto + "').");
        }
    }

    <T> T escolher(String rotulo, List<T> itens, Function<T, String> descricao) {
        view.listaNumerada(itens.stream().map(descricao).toList());
        int numero = lerInteiro(rotulo);
        if (numero < 1 || numero > itens.size()) {
            throw new IllegalArgumentException("escolha um número de 1 a " + itens.size() + ".");
        }
        return itens.get(numero - 1);
    }
}
