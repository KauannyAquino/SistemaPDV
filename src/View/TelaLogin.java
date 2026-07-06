package View;

import Controller.Autenticacao;
import Controller.VendaController;
import Model.Usuario;

import javax.swing.*;
import java.awt.*;

public class TelaLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private Autenticacao autenticacao;
    private VendaController vendaController;

    public TelaLogin(VendaController controller) {
        this.vendaController = controller;
        this.autenticacao = new Autenticacao();

        setTitle("Login");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel(" Usuário:"));
        txtUsuario = new JTextField();
        add(txtUsuario);

        add(new JLabel(" Senha:"));
        txtSenha = new JPasswordField();
        add(txtSenha);

        btnEntrar = new JButton("Entrar");
        add(btnEntrar);

        btnEntrar.addActionListener(e -> realizarLogin());
    }

    private void realizarLogin() {

        String usuario = txtUsuario.getText();

        String senha =
                new String(txtSenha.getPassword());

        Usuario usuarioLogado = autenticacao.autenticar(usuario, senha);

        if (usuarioLogado != null)  {

            JOptionPane.showMessageDialog(
                    this,
                    "Login realizado com sucesso!"
            );

            new TelaPDV(vendaController, usuarioLogado, autenticacao).setVisible(true);

            dispose();
        }
        else {

            JOptionPane.showMessageDialog(
                    this,
                    "Usuário ou senha inválidos!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}