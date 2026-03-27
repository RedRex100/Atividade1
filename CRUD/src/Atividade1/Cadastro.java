package Atividade1;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Cadastro extends JFrame {

    private JTextField txtId, txtNome, txtPreco, txtQuantidade;
    private JButton btnSalvar, btnAtualizar, btnExcluir, btnLimpar;
    private JTable tabela;
    private DefaultTableModel modelo;

    public Cadastro() {
        setTitle("Cadastro de Produtos");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        criarTabelaBanco();
        inicializarComponentes();
        listarProdutos();
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:Produtos.db");
    }

    private void criarTabelaBanco() {
        String sql = "CREATE TABLE IF NOT EXISTS Produtos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nome TEXT NOT NULL," +
                "Preco TEXT NOT NULL," +
                "Quantidade TEXT NOT NULL" +
                ")";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao criar tabela: " + e.getMessage());
        }
    }

    private void inicializarComponentes() {

        JPanel painelFormulario = new JPanel(new GridLayout(5, 2, 5, 5));

        painelFormulario.add(new JLabel("ID:"));

        txtId = new JTextField();
        txtId.setEditable(false);
        painelFormulario.add(txtId);

        painelFormulario.add(new JLabel("Nome do Produto:"));
        txtNome = new JTextField();
        painelFormulario.add(txtNome);

        painelFormulario.add(new JLabel("Preço:"));
        txtPreco = new JTextField();
        painelFormulario.add(txtPreco);

        painelFormulario.add(new JLabel("Quantidade:"));
        txtQuantidade = new JTextField();
        painelFormulario.add(txtQuantidade);

        btnSalvar = new JButton("Salvar");
        btnAtualizar = new JButton("Atualizar");
        btnExcluir = new JButton("Excluir");
        btnLimpar = new JButton("Limpar");

        painelFormulario.add(btnSalvar);
        painelFormulario.add(btnAtualizar);

        JPanel painelSul = new JPanel(new BorderLayout());
        painelSul.add(painelFormulario, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel();
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnLimpar);

        painelSul.add(painelBotoes, BorderLayout.SOUTH);

        add(painelSul, BorderLayout.NORTH);

        modelo = new DefaultTableModel();

        modelo.addColumn("ID");
        modelo.addColumn("Nome do Produto");
        modelo.addColumn("Preço");
        modelo.addColumn("Quantidade");

        tabela = new JTable(modelo);

        JScrollPane scroll = new JScrollPane(tabela);
        add(scroll, BorderLayout.CENTER);

        btnSalvar.addActionListener(e -> salvarProduto());
        btnAtualizar.addActionListener(e -> atualizarProduto());
        btnExcluir.addActionListener(e -> excluirProduto());
        btnLimpar.addActionListener(e -> limparCampos());

        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                carregarCamposDaTabela();
            }
        });
    }

    private void salvarProduto() {

        String nome = txtNome.getText().trim();
        String Preco = txtPreco.getText().trim();
        String Quantidade = txtQuantidade.getText().trim();

        if (nome.isEmpty() || Preco.isEmpty() || Quantidade.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos.");
            return;
        }

        String sql = "INSERT INTO Produtos (nome, Preco, Quantidade) VALUES (?, ?, ?)";

        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nome);
            stmt.setString(2, Preco);
            stmt.setString(3, Quantidade);

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso.");

            limparCampos();
            listarProdutos();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage());
        }
    }

    private void listarProdutos() {

        modelo.setRowCount(0);

        String sql = "SELECT * FROM Produtos";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("Preco"),
                        rs.getString("Quantidade")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao listar Produtos: " + e.getMessage());
        }
    }

    private void carregarCamposDaTabela() {

        int linha = tabela.getSelectedRow();

        if (linha != -1) {
            txtId.setText(modelo.getValueAt(linha, 0).toString());
            txtNome.setText(modelo.getValueAt(linha, 1).toString());
            txtPreco.setText(modelo.getValueAt(linha, 2).toString());
            txtQuantidade.setText(modelo.getValueAt(linha, 3).toString());
        }
    }

    private void atualizarProduto() {

        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um Produto na tabela para atualizar.");
            return;
        }

        String sql = "UPDATE Produtos SET nome = ?, Preco = ?, Quantidade = ? WHERE id = ?";

        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, txtNome.getText().trim());
            stmt.setString(2, txtPreco.getText().trim());
            stmt.setString(3, txtQuantidade.getText().trim());
            stmt.setInt(4, Integer.parseInt(txtId.getText()));

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Produto atualizado com sucesso.");

            limparCampos();
            listarProdutos();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar: " + e.getMessage());
        }
    }

    private void excluirProduto() {

        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um Produto na tabela para excluir.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir este Produto?",
                "Confirmação",
                JOptionPane.YES_NO_OPTION
        );

        if (resposta == JOptionPane.YES_OPTION) {

            String sql = "DELETE FROM Produtos WHERE id = ?";

            try (Connection conn = conectar();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, Integer.parseInt(txtId.getText()));
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Produto excluído com sucesso.");

                limparCampos();
                listarProdutos();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir: " + e.getMessage());
            }
        }
    }

    private void limparCampos() {
        txtId.setText("");
        txtNome.setText("");
        txtPreco.setText("");
        txtQuantidade.setText("");
        tabela.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Cadastro().setVisible(true));
    }
}