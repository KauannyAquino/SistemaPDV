package View;

import Controller.Autenticacao;
import Controller.VendaController;
import Model.ItemVenda;
import Model.Produto;
import Model.Usuario;
import Model.Venda;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TelaPDV extends JFrame {

    private VendaController controller;
    private Usuario operador;
    private Autenticacao autenticacao;
    private Venda vendaAtual;

    private JTextField txtCodigo, txtQuantidade, txtValorPago;
    private JTable tabelaItens;
    private DefaultTableModel modeloTabela;
    private JLabel lblTotal;

    public TelaPDV(VendaController controller, Usuario operador, Autenticacao autenticacao) {
        this.controller = controller;
        this.operador = operador;
        this.autenticacao = autenticacao;
        this.vendaAtual = new Venda();

        setTitle("Usuário: " + operador.getLogin());
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JMenuBar barraMenu = new JMenuBar();

        JMenu menuCadastros = new JMenu("Cadastrar");
        JMenuItem itemCadProduto = new JMenuItem("Novo Produto");
        menuCadastros.add(itemCadProduto);

        JMenu menuConsultas = new JMenu("Consultar");
        JMenuItem itemConsultarEstoque = new JMenuItem("Produtos");
        menuConsultas.add(itemConsultarEstoque);

        barraMenu.add(menuCadastros);
        barraMenu.add(menuConsultas);
        setJMenuBar(barraMenu);

        JPanel painelEntrada = new JPanel(new FlowLayout());
        painelEntrada.add(new JLabel("Cód. Produto:"));
        txtCodigo = new JTextField(6);
        painelEntrada.add(txtCodigo);

        painelEntrada.add(new JLabel("Qtd:"));
        txtQuantidade = new JTextField("1", 3);
        painelEntrada.add(txtQuantidade);

        JButton btnAdicionar = new JButton("Adicionar");
        painelEntrada.add(btnAdicionar);
        add(painelEntrada, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(
                new Object[]{"Item", "Cód", "Descrição", "Qtd", "Preço Un.", "Subtotal"}, 0);
        tabelaItens = new JTable(modeloTabela);
        add(new JScrollPane(tabelaItens), BorderLayout.CENTER);

        JPanel painelInferior = new JPanel(new GridLayout(2, 1));

        JPanel painelValores = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotal = new JLabel("TOTAL: R$ 0,00  ");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 20));
        painelValores.add(lblTotal);

        painelValores.add(new JLabel("Valor Pago R$:"));
        txtValorPago = new JTextField(6);
        painelValores.add(txtValorPago);

        JButton btnFecharVenda = new JButton("Finalizar Venda");
        painelValores.add(btnFecharVenda);
        painelInferior.add(painelValores);

        add(painelInferior, BorderLayout.SOUTH);

        itemConsultarEstoque.addActionListener(e -> consultarEstoque());
        itemCadProduto.addActionListener(e -> cadastrarProduto());
        btnAdicionar.addActionListener(e -> adicionarItem());
        btnFecharVenda.addActionListener(e -> fecharVenda());
    }

    private void consultarEstoque() {
        // Criamos uma tabela dinâmica dentro do próprio evento
        DefaultTableModel modeloBusca = new DefaultTableModel(new Object[]{"Código", "Nome", "Preço", "Estoque"}, 0);

        // Preenche a tabela com todos os produtos do controller
        for (Produto p : controller.getEstoqueProdutos()) {
            modeloBusca.addRow(new Object[]{p.getCodigo(), p.getNome(), "R$ " + p.getPreco(), p.getEstoque()});
        }

        JTable tabelaBusca = new JTable(modeloBusca);
        JScrollPane scroll = new JScrollPane(tabelaBusca);
        scroll.setPreferredSize(new Dimension(400, 250));

        // Exibe a listagem do estoque em um pop-up simples
        JOptionPane.showMessageDialog(TelaPDV.this, scroll, "Consulta de Estoque", JOptionPane.PLAIN_MESSAGE);
    }

    private void cadastrarProduto() {
        JTextField campoCod = new JTextField();
        JTextField campoNome = new JTextField();
        JTextField campoPreco = new JTextField();
        JTextField campoEstoque = new JTextField();
        Object[] formulario = {
                "Código do Produto (Inteiro):", campoCod,
                "Nome/Descrição:", campoNome,
                "Preço Unitário (Ex: 5.50):", campoPreco,
                "Quantidade em Estoque:", campoEstoque
        };

        int opcao = JOptionPane.showConfirmDialog(null, formulario, "Cadastro de Produto", JOptionPane.OK_CANCEL_OPTION);

        if (opcao == JOptionPane.OK_OPTION) {
            try {
                int cod = Integer.parseInt(campoCod.getText());
                String nome = campoNome.getText();
                double preco = Double.parseDouble(campoPreco.getText());
                int est = Integer.parseInt(campoEstoque.getText());

                Produto novoProd = new Produto(cod, nome, preco, est);
                boolean cadastrou = controller.cadastrarProduto(novoProd);

                if (cadastrou) {
                    JOptionPane.showMessageDialog(null, "Produto inserido no estoque!");
                } else {
                    JOptionPane.showMessageDialog(null, "Erro: Esse código de produto já existe.", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Dados numéricos inválidos fornecidos.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void adicionarItem() {
        try {
            int codigo = Integer.parseInt(txtCodigo.getText());
            int qtd = Integer.parseInt(txtQuantidade.getText());

            Produto p = controller.buscarProdutoPorCodigo(codigo);
            if (p != null) {
                if (p.getEstoque() >= qtd) {
                    ItemVenda item = new ItemVenda(p, qtd);
                    vendaAtual.adicionarItem(item);

                    // Atualiza tabela
                    int numItem = modeloTabela.getRowCount() + 1;
                    modeloTabela.addRow(new Object[]{
                            numItem, p.getCodigo(), p.getNome(), qtd, p.getPreco(), item.getSubtotal()
                    });

                    // Atualiza Total
                    lblTotal.setText(String.format("TOTAL: R$ %.2f  ", vendaAtual.calcularTotal()));

                    txtCodigo.setText("");
                    txtQuantidade.setText("1");
                    txtCodigo.requestFocus();
                } else {
                    JOptionPane.showMessageDialog(null, "Estoque insuficiente! Atual: " + p.getEstoque());
                }
            } else {
                JOptionPane.showMessageDialog(null, "Produto não encontrado!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Insira valores válidos nos campos.");
        }
    }

    private void fecharVenda() {
        if (vendaAtual.getItens().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhum item na venda!");
            return;
        }

        try {
            double valorPago = Double.parseDouble(txtValorPago.getText());
            double total = vendaAtual.calcularTotal();

            if (valorPago < total) {
                JOptionPane.showMessageDialog(null, "Valor pago é menor que o total da compra!");
                return;
            }

            boolean sucesso = controller.realizarVenda(vendaAtual);
            if (sucesso) {
                double troco = controller.getCaixa().calcularTroco(valorPago, total);

                // Geração de Comprovante Textual (Cupom Fiscal simplificado)
                StringBuilder cupom = new StringBuilder();
                cupom.append("======== MERCADINHO ========\n");
                cupom.append("Operador: ").append(operador.getLogin()).append("\n");
                cupom.append("-----------------------------\n");
                for (ItemVenda item : vendaAtual.getItens()) {
                    cupom.append(String.format("%s x%d -> R$ %.2f\n",
                            item.getProduto().getNome(), item.getQuantidade(), item.getSubtotal()));
                }
                cupom.append("-----------------------------\n");
                cupom.append(String.format("TOTAL: R$ %.2f\n", total));
                cupom.append(String.format("VALOR PAGO: R$ %.2f\n", valorPago));
                cupom.append(String.format("TROCO: R$ %.2f\n", troco));
                cupom.append("=============================");

                JOptionPane.showMessageDialog(null, new JTextArea(cupom.toString()), "Comprovante de Venda", JOptionPane.INFORMATION_MESSAGE);

                // Reiniciar PDV para próxima venda
                vendaAtual = new Venda();
                modeloTabela.setRowCount(0);
                lblTotal.setText("TOTAL: R$ 0,00  ");
                txtValorPago.setText("");
            } else {
                JOptionPane.showMessageDialog(null, "Erro ao processar estoque.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Informe o valor pago corretamente.");
        }
    }
}