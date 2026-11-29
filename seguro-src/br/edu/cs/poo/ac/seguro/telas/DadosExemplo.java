package br.edu.cs.poo.ac.seguro.telas;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.edu.cs.poo.ac.seguro.daos.ApoliceDAO;
import br.edu.cs.poo.ac.seguro.daos.SeguradoPessoaDAO;
import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;
import br.edu.cs.poo.ac.seguro.entidades.CategoriaVeiculo;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoPessoa;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;

public class DadosExemplo {

    // Grava um segurado, um veículo (placa ABC1234) e uma apólice vigente para testar a TelaSinistro.
    public static void main(String[] args) {
        SeguradoPessoa segurado = new SeguradoPessoa("Maria Silva", null, LocalDate.of(1990, 5, 10),
                BigDecimal.ZERO, "12345678900", 10000.0);
        new SeguradoPessoaDAO().incluir(segurado);

        Veiculo veiculo = new Veiculo("ABC1234", 2022, segurado, CategoriaVeiculo.BASICO);
        new VeiculoDAO().incluir(veiculo);

        Apolice apolice = new Apolice("APOL0001", veiculo, new BigDecimal("1000.00"),
                new BigDecimal("3000.00"), new BigDecimal("60000.00"), LocalDate.now().minusMonths(1));
        new ApoliceDAO().incluir(apolice);

        System.out.println("Dados de exemplo gravados (ou já existiam).");
    }
}