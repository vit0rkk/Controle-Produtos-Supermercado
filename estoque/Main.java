package br.com.estoque;

import br.com.estoque.service.EstoqueService;
import br.com.estoque.storage.ProdutoRepository;
import br.com.estoque.ui.EstoqueFrame;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Mantem a aparencia padrao do Swing como alternativa.
            }
            Path arquivo = Path.of(System.getProperty("user.home"), "EstoqueFacil", "produtos.csv");
            try {
                EstoqueService service = new EstoqueService(new ProdutoRepository(arquivo));
                new EstoqueFrame(service, arquivo).setVisible(true);
            } catch (IOException ex) {
                String mensagem = "Não foi possível abrir os dados do estoque.\n\n" + ex.getMessage()
                        + "\n\nArquivo: " + arquivo + "\n\nNenhum dado foi alterado.";
                if (GraphicsEnvironment.isHeadless()) {
                    System.err.println(mensagem);
                } else {
                    JOptionPane.showMessageDialog(null, mensagem, "Erro ao iniciar", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
