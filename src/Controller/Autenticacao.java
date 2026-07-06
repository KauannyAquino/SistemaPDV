package Controller;

import Model.Usuario;
import java.util.ArrayList;

public class Autenticacao {

    private ArrayList<Usuario> usuarios;

    public Autenticacao() {

        usuarios = new ArrayList<>();

        // Usuário padrão para testes
        usuarios.add(new Usuario("admin", "1234", "Operador Padrão"));
    }

    public Usuario autenticar(String login, String senha) {

        for (Usuario usuario : usuarios) {

            if (usuario.getLogin().equals(login) &&
                    usuario.getSenha().equals(senha)) {

                return usuario;
            }
        }

        return null;
    }
}

