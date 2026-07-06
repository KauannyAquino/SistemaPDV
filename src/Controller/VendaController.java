package Controller;

import Model.ItemVenda;
import Model.Produto;
import Model.Venda;
import Service.Caixa;

import java.util.ArrayList;

public class VendaController {

    private ArrayList<Produto> estoqueProdutos;
    private Caixa caixa;

    public VendaController() {
        estoqueProdutos = new ArrayList<>();
        caixa = new Caixa();
        inicializarEstoqueExemplo();
    }

    private void inicializarEstoqueExemplo() {
        estoqueProdutos.add(new Produto(1001, "Arroz 1kg", 6.99, 20));
        estoqueProdutos.add(new Produto(1002, "Feijão 1kg", 8.99, 30));
        estoqueProdutos.add(new Produto(1003, "Macarrão 1kg", 3.29, 15));
        estoqueProdutos.add(new Produto(1004, "Óleo de Soja 900ml", 6.49, 15));
        estoqueProdutos.add(new Produto(1005, "Sal 1kg", 2.89, 50));
        estoqueProdutos.add(new Produto(1006, "Açúcar 1kg", 2.89, 35));
        estoqueProdutos.add(new Produto(1007, "Leite em pó 200g", 6.89, 50));
        estoqueProdutos.add(new Produto(1008, "Café Solúvel", 5.39, 25));
    }

    public Produto buscarProdutoPorCodigo(int codigo) {
        for (Produto p : estoqueProdutos) {
            if (p.getCodigo() == codigo) {
                return p;
            }
        }
        return null;
    }

    public boolean cadastrarProduto(Produto novoProduto) {

        if (buscarProdutoPorCodigo(novoProduto.getCodigo()) != null) {
            return false;
        }
        estoqueProdutos.add(novoProduto);
        return true;
    }

    public boolean realizarVenda(Venda venda) {

        for (ItemVenda item : venda.getItens()) {
            if (item.getProduto().getEstoque() < item.getQuantidade()) {
                return false;
            }
        }

        for (ItemVenda item : venda.getItens()) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }
        return true;
    }

    public Caixa getCaixa() {
        return caixa;
    }

    public ArrayList<Produto> getEstoqueProdutos() {
        return estoqueProdutos;
    }
}