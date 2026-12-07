package com.equipe.Supermercado.ui;

import java.math.BigDecimal;

import com.equipe.Supermercado.exception.RegraDeNegocioException;
import com.equipe.Supermercado.model.Produto;
import com.equipe.Supermercado.service.EstoqueService;

import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Página "Frente de caixa": consulta de estoque e registro de vendas. */
public class PaginaCaixa {

    private final EstoqueService estoqueService;
    private final ObservableList<Produto> produtos;
    private final Runnable aoVendaRegistrada;

    private final TextField campoCodigo = Ui.campo("Código de barras");
    private final TextField campoQuantidade = Ui.campo("Quantidade");
    private final Label previa = Ui.rotulo("", "previa");

    private final Node raiz;

    /**
     * @param produtos          lista compartilhada, usada na prévia da venda
     * @param aoVendaRegistrada chamado após uma venda concluída (para recarregar os dados)
     */
    public PaginaCaixa(EstoqueService estoqueService, ObservableList<Produto> produtos,
            Runnable aoVendaRegistrada) {
        this.estoqueService = estoqueService;
        this.produtos = produtos;
        this.aoVendaRegistrada = aoVendaRegistrada;
        this.raiz = construir();
    }

    public Node getRaiz() {
        return raiz;
    }

    /** Preenche o formulário (usado pelo botão "Vender" da tabela de produtos). */
    public void preencher(String codigoBarras, int quantidade) {
        campoCodigo.setText(codigoBarras);
        campoQuantidade.setText(String.valueOf(quantidade));
    }

    /** Atualiza o resumo (nome, preço, estoque e total) do produto digitado. */
    public void atualizarPrevia() {
        previa.setVisible(!campoCodigo.getText().isBlank());

        String codigo = campoCodigo.getText().trim();
        Produto produto = produtos.stream()
                .filter(p -> p.getCodigoBarras().equals(codigo))
                .findFirst()
                .orElse(null);

        if (produto == null) {
            previa.setText("Produto não encontrado na lista.");
            return;
        }

        String texto = produto.getNome()
                + "\nPreço: " + Ui.formatarMoeda(produto.getPreco())
                + "   |   Estoque: " + produto.estoqueOuZero();
        try {
            int quantidade = Integer.parseInt(campoQuantidade.getText().trim());
            BigDecimal total = produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
            texto += "\nTotal da venda: " + Ui.formatarMoeda(total);
        } catch (NumberFormatException erro) {
            // quantidade ainda não é um número: mostra a prévia sem o total
        }
        previa.setText(texto);
    }

    private Node construir() {
        campoQuantidade.setText("1");
        campoCodigo.textProperty().addListener((obs, antigo, novo) -> atualizarPrevia());
        campoQuantidade.textProperty().addListener((obs, antigo, novo) -> atualizarPrevia());
        previa.setVisible(false);

        Label mensagem = Ui.rotulo("", "mensagem");
        mensagem.setVisible(false);

        Button botaoConsultar = new Button("Consultar estoque");
        botaoConsultar.getStyleClass().addAll("botao", "secundario");
        botaoConsultar.setOnAction(evento -> {
            try {
                Integer quantidade = estoqueService.obterQuantidadePorCodigo(campoCodigo.getText().trim());
                Ui.mostrarMensagem(mensagem, "Estoque atual: " + quantidade, true);
            } catch (Exception erro) {
                Ui.mostrarMensagem(mensagem, erro.getMessage(), false);
            }
        });

        Button botaoVender = new Button("Registrar venda");
        botaoVender.getStyleClass().add("botao");
        botaoVender.setOnAction(evento -> {
            try {
                Produto produto = estoqueService.processarSaidaFrenteCaixa(
                        campoCodigo.getText().trim(),
                        Integer.parseInt(campoQuantidade.getText().trim()));
                Ui.mostrarMensagem(mensagem,
                        "Venda realizada! Novo estoque de " + produto.getNome() + ": "
                                + produto.getQuantidadeEstoque(),
                        true);
                campoCodigo.clear();
                campoQuantidade.setText("1");
                aoVendaRegistrada.run();
            } catch (NumberFormatException erro) {
                Ui.mostrarMensagem(mensagem, "Quantidade inválida!", false);
            } catch (RegraDeNegocioException erro) {
                Ui.mostrarMensagem(mensagem, erro.getMessage(), false);
            } catch (Exception erro) {
                Ui.mostrarMensagem(mensagem, "Erro inesperado: " + erro.getMessage(), false);
            }
        });

        VBox formulario = new VBox(12,
                Ui.rotulo("Código de barras", "rotulo"), campoCodigo,
                Ui.rotulo("Quantidade", "rotulo"), campoQuantidade,
                previa, new HBox(10, botaoConsultar, botaoVender), mensagem);
        formulario.getStyleClass().add("cartao");
        formulario.setMaxWidth(520);

        HBox pagina = new HBox(formulario);
        pagina.setAlignment(Pos.TOP_LEFT);
        return pagina;
    }
}
