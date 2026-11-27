package br.edu.cs.poo.ac.seguro.mediators;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.math.BigDecimal;

import br.edu.cs.poo.ac.seguro.daos.ApoliceDAO;
import br.edu.cs.poo.ac.seguro.daos.SinistroDAO;
import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;
import br.edu.cs.poo.ac.seguro.entidades.Registro;
import br.edu.cs.poo.ac.seguro.entidades.Sinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;

public class SinistroMediator {
	
    private static SinistroMediator instancia;
	private VeiculoDAO daoVeiculo = new VeiculoDAO();
	private ApoliceDAO daoApolice = new ApoliceDAO();
	private SinistroDAO daoSinistro = new SinistroDAO();

	private SinistroMediator() {
    }

    public static SinistroMediator getInstancia() {
        if (instancia == null) {
            instancia = new SinistroMediator();
        }
        return instancia;
    }

	public String incluirSinistro(DadosSinistro dados, LocalDateTime dataHoraAtual) throws ExcecaoValidacaoDados {
		List<String> mensagens = new ArrayList<>();

		if (dados == null) {
			mensagens.add("Dados do sinistro devem ser informados");
			throw new ExcecaoValidacaoDados(mensagens);
		}

		if (dados.getDataHoraSinistro() == null) {
			mensagens.add("Data/hora do sinistro deve ser informada");
		} else if (dados.getDataHoraSinistro().isAfter(dataHoraAtual)) {
			mensagens.add("Data/hora do sinistro deve ser menor que a data/hora atual");
		}

		if (StringUtils.ehNuloOuBranco(dados.getPlaca())) {
			mensagens.add("Placa do Veículo deve ser informada");
		} else if (daoVeiculo.buscar(dados.getPlaca()) == null){
			mensagens.add("Veículo não cadastrado");
		}

		if (StringUtils.ehNuloOuBranco(dados.getUsuarioRegistro())) {
			mensagens.add("Usuário do registro de sinistro deve ser informado");
		}

		if (dados.getValorSinistro() <= 0) {
			mensagens.add("Valor do sinistro deve ser maior que zero");
		}

		if (TipoSinistro.getTipoSinistro(dados.getCodigoTipoSinistro()) == null) {
			mensagens.add("Código do tipo de sinistro inválido");
		}

		if (!mensagens.isEmpty()) {
			throw new ExcecaoValidacaoDados(mensagens);
		}

		Apolice apoliceVigente = null;
		Registro[] todas = daoApolice.buscarTodos();

		for (Registro r : todas) {
		    Apolice ap = (Apolice) r;
		    boolean mesmaPlaca = ap.getVeiculo().getPlaca().equals(dados.getPlaca());

			LocalDate inicio = ap.getDataInicioVigencia();
			LocalDate fim = inicio.plusYears(1);
			LocalDate diaSinistro = dados.getDataHoraSinistro().toLocalDate();
			boolean vigente = !diaSinistro.isBefore(inicio) && diaSinistro.isBefore(fim);
		    
		    if (mesmaPlaca && vigente) {
		        apoliceVigente = ap;
		        break;
		    }
		}

		if (apoliceVigente == null) {
		    mensagens.add("Não existe apólice vigente para o veículo");
		    throw new ExcecaoValidacaoDados(mensagens);
		}

		BigDecimal valorSinistro = BigDecimal.valueOf(dados.getValorSinistro());
		BigDecimal valorMaximo = apoliceVigente.getValorMaximoSegurado();
		if(valorSinistro.compareTo(valorMaximo) > 0){
			mensagens.add("Valor do sinistro não pode ultrapassar o valor máximo segurado constante na apólice");
			throw new ExcecaoValidacaoDados(mensagens);
		}

		List<Sinistro> daApolice = new ArrayList<>();
		Registro[] gravados = daoSinistro.buscarTodos();

		for (Registro r : gravados) {
		    Sinistro s = (Sinistro) r;
		    if (apoliceVigente.getNumero().equals(s.getNumeroApolice())) {
		        daApolice.add(s);
		    }
		}

		Collections.sort(daApolice, new ComparadorSinistroSequencial());

		int sequencial;
		if (daApolice.isEmpty()) {
		    sequencial = 1;
		} else {
		    sequencial = daApolice.get(daApolice.size() - 1).getSequencial() + 1;
		}

		String numero = "S" + apoliceVigente.getNumero() + String.format("%03d", sequencial);

		Veiculo veiculo = (Veiculo) daoVeiculo.buscar(dados.getPlaca());

		Sinistro sinistro = new Sinistro(
    		numero,
    		veiculo,
    		dados.getDataHoraSinistro(),
    		dataHoraAtual,
    		dados.getUsuarioRegistro(),
    		new BigDecimal(dados.getValorSinistro()),
    		TipoSinistro.getTipoSinistro(dados.getCodigoTipoSinistro())
		);

		sinistro.setNumeroApolice(apoliceVigente.getNumero());
		sinistro.setSequencial(sequencial);

		daoSinistro.incluir(sinistro);

		return numero;
	}
}
