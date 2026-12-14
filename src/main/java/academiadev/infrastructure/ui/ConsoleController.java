package academiadev.infrastructure.ui;

import academiadev.application.usecases.AutenticarUsuarioUseCase;
import academiadev.domain.entities.User;
import academiadev.domain.exceptions.BusinessException;

import java.util.List;

public class ConsoleController {

    private final ConsoleView view;
    private final ConsoleInput input;
    private final AutenticarUsuarioUseCase autenticarUsuario;
    private final AdminConsoleController adminController;
    private final AlunoConsoleController alunoController;
    private final List<String> usuariosDeTeste;

    public ConsoleController(ConsoleView view, ConsoleInput input, AutenticarUsuarioUseCase autenticarUsuario,
                             AdminConsoleController adminController, AlunoConsoleController alunoController,
                             List<String> usuariosDeTeste) {
        this.view = view;
        this.input = input;
        this.autenticarUsuario = autenticarUsuario;
        this.adminController = adminController;
        this.alunoController = alunoController;
        this.usuariosDeTeste = usuariosDeTeste;
    }

    public void run() {
        view.cabecalho(usuariosDeTeste);
        try {
            while (true) {
                view.mensagem("");
                String email = input.lerTexto("E-mail para entrar (ou sair)");
                if (email.equalsIgnoreCase("sair")) {
                    break;
                }
                entrar(email);
            }
        } catch (EntradaEncerradaException e) {
            view.mensagem("");
        }
        view.despedida();
    }

    private void entrar(String email) {
        User usuario;
        try {
            usuario = autenticarUsuario.execute(email);
        } catch (BusinessException e) {
            view.erro(e.getMessage());
            return;
        }
        view.boasVindas(usuario);
        if (usuario.isAdmin()) {
            adminController.abrir(usuario);
        } else {
            alunoController.abrir(usuario);
        }
    }
}
