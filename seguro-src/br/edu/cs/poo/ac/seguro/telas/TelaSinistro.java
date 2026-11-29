package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;
import br.edu.cs.poo.ac.seguro.mediators.DadosSinistro;
import br.edu.cs.poo.ac.seguro.mediators.SinistroMediator;

public class TelaSinistro extends JFrame implements ActionListener {

    private SinistroMediator mediator = SinistroMediator.getInstancia();

    private JTextField txtPlaca;
    private JTextField txtDataHora;
    private JTextField txtUsuario;
    private JTextField txtValor;
    private JComboBox<String> cmbTipo;

    private JButton btnIncluir;
    private JButton btnLimpar;

    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public TelaSinistro() {
        super("Registro de Sinistro");
        montarTela();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 300);
        setLocationRelativeTo(null);
    }

    private void montarTela() {
        JPanel painelDados = new JPanel(new GridLayout(0, 2, 5, 5));
        painelDados.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        painelDados.add(new JLabel("Placa do veículo:"));
        txtPlaca = new JTextField();
        painelDados.add(txtPlaca);

        painelDados.add(new JLabel("Data/hora (dd/MM/yyyy HH:mm):"));
        txtDataHora = new JTextField();
        painelDados.add(txtDataHora);

        painelDados.add(new JLabel("Usuário do registro:"));
        txtUsuario = new JTextField();
        painelDados.add(txtUsuario);

        painelDados.add(new JLabel("Valor do sinistro:"));
        txtValor = new JTextField();
        painelDados.add(txtValor);

        painelDados.add(new JLabel("Tipo de sinistro:"));
        cmbTipo = new JComboBox<>();
        for (TipoSinistro tipo : TipoSinistro.values()) {
            cmbTipo.addItem(tipo.getNome());
        }
        painelDados.add(cmbTipo);

        JPanel painelBotoes = new JPanel(new FlowLayout());
        btnIncluir = new JButton("Incluir");
        btnIncluir.addActionListener(this);
        painelBotoes.add(btnIncluir);

        btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(this);
        painelBotoes.add(btnLimpar);

        add(painelDados, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnIncluir) {
            incluir();
        } else if (e.getSource() == btnLimpar) {
            limpar();
        }
    }

    // Lê os campos, chama o mediator e mostra o número gerado ou as mensagens de erro.
    private void incluir() {
        LocalDateTime dataHora = null;
        String textoData = txtDataHora.getText().trim();
        if (!textoData.isEmpty()) {
            try {
                dataHora = LocalDateTime.parse(textoData, FORMATO_DATA_HORA);
            } catch (DateTimeParseException ex) {
                mostrarErro("Data/hora inválida. Use o formato dd/MM/yyyy HH:mm");
                return;
            }
        }

        double valor = 0;
        String textoValor = txtValor.getText().trim().replace(",", ".");
        if (!textoValor.isEmpty()) {
            try {
                valor = Double.parseDouble(textoValor);
            } catch (NumberFormatException ex) {
                mostrarErro("Valor inválido. Digite apenas números, por exemplo 1500.50");
                return;
            }
        }

        int codigoTipo = TipoSinistro.values()[cmbTipo.getSelectedIndex()].getCodigo();
        DadosSinistro dados = new DadosSinistro(txtPlaca.getText().trim(), dataHora,
                txtUsuario.getText().trim(), valor, codigoTipo);

        try {
            String numero = mediator.incluirSinistro(dados, LocalDateTime.now());
            JOptionPane.showMessageDialog(this, "Sinistro registrado com sucesso.\nNúmero: " + numero);
            limpar();
        } catch (ExcecaoValidacaoDados ex) {
            mostrarErro(String.join("\n", ex.getMensagens()));
        }
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void limpar() {
        txtPlaca.setText("");
        txtDataHora.setText("");
        txtUsuario.setText("");
        txtValor.setText("");
        cmbTipo.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        TelaSinistro tela = new TelaSinistro();
        tela.setVisible(true);
    }
}