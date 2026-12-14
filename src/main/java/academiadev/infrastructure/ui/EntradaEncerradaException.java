package academiadev.infrastructure.ui;

class EntradaEncerradaException extends RuntimeException {

    EntradaEncerradaException() {
        super("A entrada do console foi encerrada.");
    }
}
