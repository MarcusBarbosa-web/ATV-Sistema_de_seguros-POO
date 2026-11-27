# Sistema de Seguros - POO

Projeto da disciplina de Programação Orientada a Objetos (Cesar School). É um sistema de seguros de veículos em Java, que gerencia segurados, veículos, apólices e sinistros, com persistência de objetos em arquivos.

## Funcionalidades

- Cadastro de segurados (pessoa física e empresa), com validação de CPF e CNPJ
- Cadastro de veículos, apólices e sinistros
- Registro de sinistros com validações: veículo cadastrado, apólice vigente (1 ano a partir do início), valor máximo segurado e geração do número do sinistro (S + número da apólice + sequencial de 3 dígitos)
- Telas em Java Swing para cadastro de segurados

## Conceitos de POO aplicados

- **Polimorfismo e classes abstratas:** `Segurado` é abstrata, com `SeguradoPessoa` e `SeguradoEmpresa` como filhas; o `Veiculo` guarda um único `proprietario` do tipo `Segurado`
- **Interface:** `Registro`, que define o identificador único (`getIdUnico()`) de qualquer entidade gravável
- **DAO genérico:** `DAOGenerico` implementa o CRUD uma única vez para todas as entidades; `SeguradoDAO` agrupa os DAOs de segurado
- **Singleton:** os mediators têm uma única instância
- **Exceção própria:** `ExcecaoValidacaoDados`, que acumula as mensagens de erro de validação
- **Comparator:** `ComparadorSinistroSequencial`, usado para achar o maior sequencial de sinistros de uma apólice

## Estrutura do projeto

seguro-src/br/edu/cs/poo/ac/seguro/

- `entidades/`: Segurado, SeguradoPessoa, SeguradoEmpresa, Veiculo, Apolice, Sinistro, Registro e enums
- `daos/`: DAOGenerico, SeguradoDAO e os DAOs de cada entidade
- `mediators/`: regras de negócio e validações (SinistroMediator, DadosSinistro, entre outros)
- `excecoes/`: ExcecaoValidacaoDados
- `telas/`: interfaces gráficas em Swing
- `testes/`: testes automatizados com JUnit

## Tecnologias

- Java (JDK 11 ou superior)
- JUnit 5
- Lombok
- Biblioteca de persistência de objetos fornecida pela disciplina (PersistenciaObjetos.jar)

## Como executar

1. Clone o repositório
2. Abra a pasta no VS Code (ou Eclipse) com suporte a Java
3. Adicione à pasta `lib` os jars do Lombok e da biblioteca de persistência, e inclua-os no classpath do projeto
4. Rode os testes da pasta `testes` com o JUnit

## Autor

Marcus Barbosa - estudante de Ciência da computação
