package br.edu.cs.poo.ac.seguro.daos;

import br.edu.cesarschool.next.oo.persistenciaobjetos.CadastroObjetos;
import br.edu.cs.poo.ac.seguro.entidades.Registro;

public abstract class DAOGenerico<T extends Registro> {
	private CadastroObjetos cadastro;

	public DAOGenerico() {
	    cadastro = new CadastroObjetos(getClasseEntidade());
	}

	public abstract Class<? extends T> getClasseEntidade();

	@SuppressWarnings("unchecked")
	public T buscar(String id) {
		return (T)cadastro.buscar(id);
	}
	public boolean incluir(T registro) {
		if (buscar(registro.getIdUnico()) != null) {
			return false;
		} else {
			cadastro.incluir(registro, registro.getIdUnico());
			return true;
		}
	}
	public boolean alterar(T registro) {
		if (buscar(registro.getIdUnico()) == null) {
			return false;
		} else {
			cadastro.alterar(registro, registro.getIdUnico());
			return true;
		}
	}
	public boolean excluir(String id) {
		if (buscar(id) == null) {
			return false;
		} else {
			cadastro.excluir(id);
			return true;
		}
	}
	public Registro[] buscarTodos() {
    	var busca = cadastro.buscarTodos();
    	if (busca == null) {
        return new Registro[0];
    	}
    	Registro[] registros = new Registro[busca.length];
    	for (int i = 0; i < busca.length; i++) {
       		registros[i] = (Registro) busca[i];
    	}
    	return registros;
	}
}
