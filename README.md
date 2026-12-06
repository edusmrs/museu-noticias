# Módulo de Notícias – Museu Treze de Maio

Trabalho final de Laboratório de Desenvolvimento de Software.

Este módulo permite que a equipe do museu cadastre e publique notícias. Os usuários cadastrados acompanham as publicações em um feed.

**Tecnologias:** Java 17, JavaFX (telas em FXML), Maven, MySQL, JDBC com PreparedStatement.

---

## Funcionalidades

- Cadastro de usuários, login e logout. As senhas são guardadas com hash (PBKDF2), nunca em texto puro.
- Três perfis de acesso:
  - **Administrador:** gerencia usuários e categorias e também publica notícias.
  - **Editor:** equipe do museu. Cadastra, edita e publica notícias.
  - **Leitor:** comunidade e pesquisadores. Acompanha o feed.
- O administrador pode ativar e desativar usuários. Usuário desativado não consegue entrar.
- Cada usuário pode editar os próprios dados e a própria senha.
- Cadastro de categorias.
- Cadastro de notícias com título, resumo, texto, imagem de capa, categoria, autor, data de publicação e situação (rascunho, publicada ou arquivada).
- Feed com:
  - somente as notícias publicadas, da mais recente para a mais antiga;
  - notícias em destaque no topo;
  - filtro por categoria e busca por palavra-chave;
  - visualização completa da notícia.

---

## Como executar

### 1. Preparar o banco de dados

Com o MySQL rodando, execute os dois scripts da pasta `sql`, nesta ordem:

1. `sql/01_criacao.sql`: cria o banco `museu_noticias` e as tabelas.
2. `sql/02_carga_inicial.sql`: cadastra usuários de teste, categorias e notícias de exemplo.

No MySQL Workbench: **File › Open SQL Script**, abra o arquivo e clique no raio (Execute).

Pelo terminal:

```
mysql -u root -p < sql/01_criacao.sql
mysql -u root -p < sql/02_carga_inicial.sql
```

### 2. Configurar a conexão

Na pasta raiz do projeto, copie o arquivo `db.properties.example` com o nome `db.properties` e coloque o usuário e a senha do seu MySQL:

```
db.url=jdbc:mysql://localhost:3306/museu_noticias?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true
db.usuario=root
db.senha=sua_senha_aqui
```

O `db.properties` não vai para o GitHub, porque está no `.gitignore`.

### 3. Rodar o projeto (IntelliJ IDEA)

1. **File › Open** e escolha a pasta do projeto. O IntelliJ reconhece o `pom.xml`.
2. Espere o Maven baixar as dependências. Se precisar, use o painel Maven › **Reload All Maven Projects**.
3. Para rodar, use um destes caminhos:
   - abra `src/main/java/inf/fontoura/noticias/Main.java` e clique no ▶ ao lado do `main`; ou
   - no painel Maven, vá em **Plugins › javafx › javafx:run**.

> O projeto precisa ser executado a partir da pasta raiz, porque é lá que ficam o `db.properties` e a pasta `imagens`. Esse já é o padrão do IntelliJ.

### Usuários de teste

| Perfil | E-mail | Senha |
|---|---|---|
| Administrador | admin@museu.com | admin123 |
| Editor | editor@museu.com | editor123 |
| Leitor | leitor@museu.com | leitor123 |

Também é possível criar uma conta de leitor pela tela de login, no link **"Cadastre-se"**.

---

## Organização do código

```
src/main/java/inf/fontoura/noticias
├── Main.java         classe principal: abre a janela e troca as telas
├── model/            Usuario (abstrata), Administrador, Editor, Leitor, Perfil, Categoria, Noticia, SituacaoNoticia
├── db/               Db: abre a conexão com o MySQL lendo o db.properties
├── dao/              comandos SQL: UsuarioDAO, CategoriaDAO, NoticiaDAO
├── controller/       controllers das telas (validações e mensagens)
└── util/             SenhaUtil (hash da senha) e Sessao (usuário logado)

src/main/resources/inf/fontoura/noticias
├── view/             telas .fxml (podem ser abertas no Scene Builder)
└── css/style.css     estilo visual

sql/                  scripts de criação e carga inicial
imagens/              imagens de capa das notícias
```

Caminho de uma ação: **Tela (FXML) → Controller → DAO → Db → MySQL**

### Conceitos de POO aplicados

- **Encapsulamento:** os atributos são privados e acessados por getters e setters.
- **Herança e classe abstrata:** `Usuario` é abstrata e é a base de `Administrador`, `Editor` e `Leitor`.
- **Polimorfismo:** cada perfil sobrescreve `getPerfil()`, `podePublicarNoticias()`, `podeGerenciarCategorias()` e `podeGerenciarUsuarios()`. O menu usa esses métodos para decidir quais botões aparecem.
- **Segurança:** todo SQL usa `PreparedStatement` com `?`. Nenhum valor digitado é concatenado no SQL.
