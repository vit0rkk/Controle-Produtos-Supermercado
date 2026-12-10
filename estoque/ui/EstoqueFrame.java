package br.com.estoque.ui;

import br.com.estoque.model.Produto;
import br.com.estoque.service.EstoqueService;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

/** Janela principal de administracao de produtos. */
public final class EstoqueFrame extends JFrame {
    private static final Color FUNDO = new Color(246, 247, 249);
    private static final Color BRANCO = Color.WHITE;
    private static final Color TEXTO = new Color(39, 47, 58);
    private static final Color SECUNDARIO = new Color(104, 114, 126);
    private static final Color LINHA = new Color(226, 231, 236);
    private static final Color AZUL = new Color(43, 99, 190);
    private static final Color VERMELHO = new Color(185, 62, 62);
    private static final Font FONTE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final EstoqueService service;
    private final ModeloProduto modelo = new ModeloProduto();
    private final JTable tabela = new JTable(modelo);
    private final TableRowSorter<ModeloProduto> ordenador = new TableRowSorter<>(modelo);
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(PT_BR);
    private final JLabel totalProdutos = criarMetrica();
    private final JLabel totalUnidades = criarMetrica();
    private final JLabel totalBaixo = criarMetrica();
    private final JLabel valorEstoque = criarMetrica();
    private final CampoBusca campoBusca = new CampoBusca();
    private final JCheckBox somenteBaixo = new JCheckBox("Somente estoque baixo");
    private final Botao botaoEditar = new Botao("Editar produto", BRANCO, TEXTO, true);
    private final Botao botaoExcluir = new Botao("Excluir produto", BRANCO, VERMELHO, true);
    private final Botao botaoEntrada = new Botao("+ Entrada", AZUL, BRANCO, false);
    private final Botao botaoSaida = new Botao("− Saída", BRANCO, TEXTO, true);

    public EstoqueFrame(EstoqueService service, Path arquivo) {
        super("Estoque Fácil — Controle de Produtos");
        this.service = service;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(890, 585));
        setSize(1100, 735);
        setLocationRelativeTo(null);

        JPanel corpo = new JPanel(new BorderLayout(0, 19));
        corpo.setBackground(FUNDO);
        corpo.setBorder(new EmptyBorder(24, 26, 16, 26));
        setContentPane(corpo);
        corpo.add(criarTopo(), BorderLayout.NORTH);
        corpo.add(criarAreaTabela(), BorderLayout.CENTER);

        JLabel rodape = new JLabel("Salvamento automático  •  Arquivo: " + arquivo.toAbsolutePath());
        rodape.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        rodape.setForeground(SECUNDARIO);
        rodape.setToolTipText("Produtos persistidos neste arquivo, mesmo após fechar o programa.");
        corpo.add(rodape, BorderLayout.SOUTH);

        configurarTabela();
        instalarEventos();
        atualizarTudo();
    }

    private JPanel criarTopo() {
        JPanel topo = new JPanel();
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Controle de estoque");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        titulo.setForeground(TEXTO);
        JLabel subtitulo = new JLabel("Cadastre produtos, acompanhe quantidades e registre entradas e saídas.");
        subtitulo.setForeground(SECUNDARIO);
        subtitulo.setFont(FONTE);
        titulos.add(titulo);
        titulos.add(Box.createVerticalStrut(4));
        titulos.add(subtitulo);
        cabecalho.add(titulos, BorderLayout.WEST);

        Botao novo = new Botao("+ Novo produto", AZUL, BRANCO, false);
        novo.setPreferredSize(new Dimension(158, 42));
        novo.addActionListener(e -> abrirFormulario(null));
        JPanel lado = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 3));
        lado.setOpaque(false);
        lado.add(novo);
        cabecalho.add(lado, BorderLayout.EAST);
        topo.add(cabecalho);
        topo.add(Box.createVerticalStrut(20));

        JPanel cards = new JPanel(new GridLayout(1, 4, 13, 0));
        cards.setOpaque(false);
        cards.add(criarCartao("Produtos cadastrados", totalProdutos));
        cards.add(criarCartao("Unidades no estoque", totalUnidades));
        cards.add(criarCartao("Estoque baixo / zerado", totalBaixo));
        cards.add(criarCartao("Valor total estimado", valorEstoque));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        topo.add(cards);
        return topo;
    }

    private JPanel criarCartao(String rotulo, JLabel valor) {
        JPanel cartao = new PainelArredondado();
        cartao.setLayout(new BorderLayout(0, 9));
        cartao.setBorder(new EmptyBorder(17, 18, 17, 18));
        JLabel label = new JLabel(rotulo);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(SECUNDARIO);
        cartao.add(label, BorderLayout.NORTH);
        cartao.add(valor, BorderLayout.CENTER);
        return cartao;
    }

    private JPanel criarAreaTabela() {
        JPanel conteudo = new JPanel(new BorderLayout(0, 14));
        conteudo.setBackground(BRANCO);
        conteudo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINHA, 1), new EmptyBorder(18, 17, 14, 17)));

        JPanel ferramentas = new JPanel();
        ferramentas.setOpaque(false);
        ferramentas.setLayout(new BoxLayout(ferramentas, BoxLayout.Y_AXIS));
        JLabel tituloTabela = new JLabel("Produtos cadastrados");
        tituloTabela.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tituloTabela.setForeground(TEXTO);
        ferramentas.add(tituloTabela);
        ferramentas.add(Box.createVerticalStrut(11));

        JPanel filtros = new JPanel(new BorderLayout(12, 0));
        filtros.setOpaque(false);
        campoBusca.setPreferredSize(new Dimension(450, 39));
        campoBusca.setFont(FONTE);
        campoBusca.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINHA, 1), new EmptyBorder(8, 12, 8, 12)));
        filtros.add(campoBusca, BorderLayout.CENTER);
        somenteBaixo.setBackground(BRANCO);
        somenteBaixo.setFont(FONTE);
        somenteBaixo.setForeground(TEXTO);
        filtros.add(somenteBaixo, BorderLayout.EAST);
        ferramentas.add(filtros);
        conteudo.add(ferramentas, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(LINHA));
        scroll.getViewport().setBackground(BRANCO);
        conteudo.add(scroll, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        acoes.setOpaque(false);
        for (Botao b : new Botao[] {botaoEntrada, botaoSaida, botaoEditar, botaoExcluir}) {
            b.setPreferredSize(new Dimension(b == botaoEditar || b == botaoExcluir ? 139 : 120, 38));
            acoes.add(b);
        }
        conteudo.add(acoes, BorderLayout.SOUTH);
        return conteudo;
    }

    private void configurarTabela() {
        tabela.setRowSorter(ordenador);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(43);
        tabela.setFont(FONTE);
        tabela.setForeground(TEXTO);
        tabela.setBackground(BRANCO);
        tabela.setSelectionBackground(new Color(229, 239, 252));
        tabela.setSelectionForeground(TEXTO);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(new Color(239, 241, 244));
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(new Color(245, 247, 250));
        tabela.getTableHeader().setForeground(SECUNDARIO);
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 40));
        tabela.getTableHeader().setReorderingAllowed(false);

        int[] tamanhos = {110, 235, 130, 80, 90, 110, 115};
        for (int i = 0; i < tamanhos.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(tamanhos[i]);
        }
        tabela.getColumnModel().getColumn(5).setCellRenderer(new RenderizadorMoeda());
        tabela.getColumnModel().getColumn(6).setCellRenderer(new RenderizadorStatus());
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(3).setCellRenderer(centro);
        tabela.getColumnModel().getColumn(4).setCellRenderer(centro);
    }

    private void instalarEventos() {
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) atualizarBotoes();
        });
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && getSelecionado() != null) abrirFormulario(getSelecionado());
            }
        });
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { atualizarFiltro(); }
            public void removeUpdate(DocumentEvent e) { atualizarFiltro(); }
            public void changedUpdate(DocumentEvent e) { atualizarFiltro(); }
        });
        somenteBaixo.addActionListener(e -> atualizarFiltro());
        botaoEntrada.addActionListener(e -> movimentar(true));
        botaoSaida.addActionListener(e -> movimentar(false));
        botaoEditar.addActionListener(e -> abrirFormulario(getSelecionado()));
        botaoExcluir.addActionListener(e -> excluirSelecionado());
    }

    private void atualizarTudo() {
        List<Produto> lista = service.listar();
        modelo.setProdutos(lista);
        long unidades = 0;
        long baixos = 0;
        BigDecimal valor = BigDecimal.ZERO;
        for (Produto p : lista) {
            unidades += p.getQuantidade();
            if (p.estaAbaixoMinimo()) baixos++;
            valor = valor.add(p.getPreco().multiply(BigDecimal.valueOf(p.getQuantidade())));
        }
        NumberFormat inteiro = NumberFormat.getIntegerInstance(PT_BR);
        totalProdutos.setText(inteiro.format(lista.size()));
        totalUnidades.setText(inteiro.format(unidades));
        totalBaixo.setText(inteiro.format(baixos));
        valorEstoque.setText(moeda.format(valor));
        atualizarFiltro();
        atualizarBotoes();
    }

    private void atualizarFiltro() {
        String texto = campoBusca.getText().strip().toLowerCase(PT_BR);
        boolean baixo = somenteBaixo.isSelected();
        ordenador.setRowFilter(new RowFilter<ModeloProduto, Integer>() {
            @Override public boolean include(Entry<? extends ModeloProduto, ? extends Integer> entrada) {
                Produto p = modelo.getProduto(entrada.getIdentifier());
                if (baixo && !p.estaAbaixoMinimo()) return false;
                return texto.isEmpty() || p.getNome().toLowerCase(PT_BR).contains(texto)
                        || p.getCodigo().toLowerCase(PT_BR).contains(texto)
                        || p.getCategoria().toLowerCase(PT_BR).contains(texto);
            }
        });
    }

    private void atualizarBotoes() {
        boolean selecionado = getSelecionado() != null;
        botaoEntrada.setEnabled(selecionado);
        botaoSaida.setEnabled(selecionado);
        botaoEditar.setEnabled(selecionado);
        botaoExcluir.setEnabled(selecionado);
    }

    private Produto getSelecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : modelo.getProduto(tabela.convertRowIndexToModel(linha));
    }

    private void abrirFormulario(Produto existente) {
        JTextField codigo = new JTextField(existente == null ? "" : existente.getCodigo(), 22);
        JTextField nome = new JTextField(existente == null ? "" : existente.getNome(), 22);
        JTextField categoria = new JTextField(existente == null ? "Geral" : existente.getCategoria(), 22);
        JTextField preco = new JTextField(existente == null ? "0,00" : existente.getPreco().toPlainString().replace('.', ','), 22);
        JTextField quantidade = new JTextField(existente == null ? "0" : Integer.toString(existente.getQuantidade()), 22);
        JTextField minimo = new JTextField(existente == null ? "5" : Integer.toString(existente.getEstoqueMinimo()), 22);
        if (existente != null) {
            codigo.setEditable(false);
            quantidade.setEditable(false);
            codigo.setBackground(FUNDO);
            quantidade.setBackground(FUNDO);
        }

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(new EmptyBorder(9, 5, 5, 5));
        adicionarCampo(formulario, 0, "Código / código de barras", codigo);
        adicionarCampo(formulario, 1, "Nome do produto", nome);
        adicionarCampo(formulario, 2, "Categoria", categoria);
        adicionarCampo(formulario, 3, "Preço unitário (R$)", preco);
        adicionarCampo(formulario, 4, "Quantidade inicial", quantidade);
        adicionarCampo(formulario, 5, "Estoque mínimo para alerta", minimo);
        if (existente != null) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
            g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(8, 3, 0, 3);
            JLabel aviso = new JLabel("Para mudar a quantidade, use Entrada ou Saída na tela principal.");
            aviso.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            aviso.setForeground(SECUNDARIO);
            formulario.add(aviso, g);
        }
        String titulo = existente == null ? "Cadastrar novo produto" : "Editar produto";
        while (true) {
            int resposta = JOptionPane.showConfirmDialog(this, formulario, titulo,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (resposta != JOptionPane.OK_OPTION) return;
            try {
                Produto p = new Produto(codigo.getText(), nome.getText(), categoria.getText(),
                        lerPreco(preco.getText()), lerNumero(quantidade.getText(), "quantidade"),
                        lerNumero(minimo.getText(), "estoque mínimo"));
                if (existente == null) service.cadastrar(p);
                else service.editar(existente.getCodigo(), p);
                atualizarTudo();
                return;
            } catch (IllegalArgumentException | IOException ex) {
                mostrarErro(ex.getMessage());
            }
        }
    }

    private static void adicionarCampo(JPanel formulario, int linha, String rotulo, JTextField campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = linha; g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(8, 3, 8, 12);
        JLabel label = new JLabel(rotulo);
        label.setFont(FONTE);
        label.setForeground(TEXTO);
        formulario.add(label, g);
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 3, 5, 3);
        campo.setFont(FONTE);
        campo.setPreferredSize(new Dimension(205, 32));
        formulario.add(campo, g);
    }

    private void movimentar(boolean entrada) {
        Produto produto = getSelecionado();
        if (produto == null) return;
        String nome = entrada ? "Entrada de estoque" : "Saída de estoque";
        String digitado = JOptionPane.showInputDialog(this,
                "Produto: " + produto.getNome() + "\nQuantidade atual: " + produto.getQuantidade()
                        + "\n\nQuantas unidades deseja " + (entrada ? "adicionar" : "retirar") + "?",
                nome, JOptionPane.QUESTION_MESSAGE);
        if (digitado == null) return;
        try {
            int qtd = lerNumero(digitado, "quantidade");
            if (qtd == 0) throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
            service.movimentar(produto.getCodigo(), qtd, entrada);
            atualizarTudo();
        } catch (IllegalArgumentException | IOException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void excluirSelecionado() {
        Produto p = getSelecionado();
        if (p == null) return;
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o produto \"" + p.getNome() + "\"?\nEssa ação não pode ser desfeita.",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) return;
        try {
            service.excluir(p.getCodigo());
            atualizarTudo();
        } catch (IllegalArgumentException | IOException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Não foi possível concluir", JOptionPane.ERROR_MESSAGE);
    }

    private static int lerNumero(String texto, String campo) {
        try {
            int n = Integer.parseInt(texto.trim());
            if (n < 0) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Informe um número inteiro não negativo para " + campo + ".");
        }
    }

    private static BigDecimal lerPreco(String texto) {
        String normalizado = texto.trim().replace("R$", "").replace(" ", "");
        if (normalizado.contains(",")) normalizado = normalizado.replace(".", "").replace(',', '.');
        try {
            return new BigDecimal(normalizado).setScale(2, RoundingMode.UNNECESSARY);
        } catch (NumberFormatException | ArithmeticException ex) {
            throw new IllegalArgumentException("Informe um preço válido com até duas casas decimais (ex.: 19,90).");
        }
    }

    private static JLabel criarMetrica() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(TEXTO);
        return label;
    }

    private static final class ModeloProduto extends AbstractTableModel {
        private static final String[] COLUNAS = {"Código", "Produto", "Categoria", "Quantidade", "Mínimo", "Preço unit.", "Situação"};
        private List<Produto> produtos = new ArrayList<>();
        void setProdutos(List<Produto> novos) { produtos = new ArrayList<>(novos); fireTableDataChanged(); }
        Produto getProduto(int linha) { return produtos.get(linha); }
        @Override public int getRowCount() { return produtos.size(); }
        @Override public int getColumnCount() { return COLUNAS.length; }
        @Override public String getColumnName(int coluna) { return COLUNAS[coluna]; }
        @Override public Class<?> getColumnClass(int coluna) {
            if (coluna == 3 || coluna == 4) return Integer.class;
            if (coluna == 5) return BigDecimal.class;
            return String.class;
        }
        @Override public Object getValueAt(int linha, int coluna) {
            Produto p = produtos.get(linha);
            switch (coluna) {
                case 0: return p.getCodigo();
                case 1: return p.getNome();
                case 2: return p.getCategoria();
                case 3: return p.getQuantidade();
                case 4: return p.getEstoqueMinimo();
                case 5: return p.getPreco();
                case 6: return p.getQuantidade() == 0 ? "Sem estoque" : p.estaAbaixoMinimo() ? "Estoque baixo" : "Normal";
                default: return "";
            }
        }
        @Override public boolean isCellEditable(int linha, int coluna) { return false; }
    }

    private final class RenderizadorMoeda extends DefaultTableCellRenderer {
        RenderizadorMoeda() { setHorizontalAlignment(SwingConstants.RIGHT); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean selecionado,
                boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(t, v, selecionado, foco, linha, coluna);
            setText(v instanceof BigDecimal ? moeda.format(v) : "");
            setBorder(new EmptyBorder(0, 2, 0, 13));
            return this;
        }
    }

    private static final class RenderizadorStatus extends DefaultTableCellRenderer {
        RenderizadorStatus() { setHorizontalAlignment(SwingConstants.CENTER); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean selecionado,
                boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(t, v, selecionado, foco, linha, coluna);
            String status = v.toString();
            setForeground("Normal".equals(status) ? new Color(33, 125, 79) : new Color(183, 86, 30));
            setFont(getFont().deriveFont(Font.BOLD, 12f));
            return this;
        }
    }

    private static final class CampoBusca extends JTextField {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !hasFocus()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setFont(getFont());
                g2.setColor(new Color(153, 160, 170));
                g2.drawString("Pesquisar por código, nome ou categoria...", getInsets().left + 2,
                        (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
                g2.dispose();
            }
        }
    }

    private static final class PainelArredondado extends JPanel {
        PainelArredondado() { setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BRANCO);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(LINHA);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class Botao extends JButton {
        private final Color fundo;
        private final Color contorno;
        private final boolean contornado;
        Botao(String texto, Color fundo, Color corTexto, boolean contornado) {
            super(texto);
            this.fundo = fundo;
            this.contorno = LINHA;
            this.contornado = contornado;
            setForeground(corTexto);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color cor = fundo;
            if (!isEnabled()) cor = new Color(232, 235, 239);
            else if (getModel().isPressed()) cor = contornado ? new Color(225, 232, 241) : new Color(29, 76, 150);
            else if (getModel().isRollover()) cor = contornado ? new Color(242, 246, 250) : new Color(35, 86, 173);
            g2.setColor(cor);
            g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
            if (contornado) {
                g2.setColor(contorno);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
