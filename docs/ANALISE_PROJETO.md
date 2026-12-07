# DailyDev — Análise do projeto (estado atual × proposta × requisitos da fase)

> Análise feita sobre a branch `main` (commit `984e7fe`), o **Documento de Proposta (1ª Etapa)** e o **Protótipo Android (PDF, 19 slides)**.

---

## 1. Qual é a ideia do app

**DailyDev = "Duolingo + TikTok para aprender programação".**

- **Problema:** cursos de programação são trilhas lineares iguais para todos; quem já sabe se entedia, quem trava desiste, o erro não vira revisão e falta constância.
- **Solução:** lições curtas (explicação + questão, às vezes com código) entregues num **feed adaptativo**: o próximo conteúdo é escolhido por um **motor de recomendação** com base no desempenho do aluno.
- **Como a recomendação funciona (v1 da proposta):** cada aluno tem uma **pontuação de 0 a 100 por conteúdo** (loops, condicionais, funções…). O app pega o conteúdo de **menor pontuação**, busca uma lição de nível adequado; se acertar a pontuação sobe (10 → 25), se errar cai (10 → 5) e **uma revisão é agendada 3 lições à frente**. Evolução futura: v2 repetição espaçada, v3 IA treinada.
- **Gamificação:** XP por lição, **níveis de dev** (Estagiário/Júnior/Pleno/Sênior), **sequência diária (streak)**, moedas + loja (o protótipo tem loja; o texto de gamificação do documento diz "sem economias virtuais" — **há uma contradição na própria proposta que vale a equipe decidir**).

### Telas do protótipo (slides 13–18)

| # | Tela | Conteúdo |
|---|------|----------|
| 1 | Login / Criar personagem | E-mail + senha, "Criar conta"; criar o dev: nick, cor, acessório (óculos/fone/boné), trilha (Front/Back/Full-stack); depois vem o questionário inicial |
| 2 | Home | Streak ("7 dias") e XP no topo, "Descubra seu nível" (testes Júnior/Pleno/Sênior), lições recomendadas com progresso (3/5) |
| 3 | Lição | Questão curta com código, 4 alternativas, **feedback na hora** ("Correto! +20 XP"), botão Próxima, **dica** |
| 4 | Teste de nível | Com cronômetro, uma questão por vez, posiciona o aluno em Júnior/Pleno/Sênior |
| 5 | Loja | Moedas; Poção de EXP (2× XP 30 min), Dicas, Visuais do personagem |
| 6 | Menu/Perfil | Nick, "Júnior · Nível 7", XP 69/150, Perfil, Configurações, Comunidade, Amigos, Tema, Sair |

Bottom bar do protótipo: **Início · Lições · Testes · Loja · Menu** (o app hoje tem 3: Início · Lições · Menu).

---

## 2. O que o app faz hoje (o que já está implementado)

| Área | O que existe | Arquivos |
|------|--------------|----------|
| Modelos de domínio | `Licao`, `Questao`, `Assunto`, `Tentativa`, `Usuario`, `NivelUsuario` com validações (`require`) | `model/` |
| Catálogo de lições | Lido do **Cloud Firestore** (`assuntos`, `licoes`). Existe também um catálogo **hardcoded com 20 lições** (`LicaoRepositoryLocal`) que **não é usado** em lugar nenhum | `data/LicaoRepository*.kt` |
| Motor de recomendação | Interface `MotorRecomendacao` (**Strategy**) + `RecomendadorSimples` (não usado) + `RecomendadorAdaptativo` (score: inédita +45, revisão por nota, média do assunto, aderência ao nível, penaliza as 3 últimas) | `recomendacao/` |
| Fluxo da lição | Explicação → questões → resultado, com `LicaoViewModel`, `LicaoUiState` (sealed) e padrão **State** (`EtapaExplicacao/Questao/Resultado`) | `ui/telas/licao/` |
| Progresso | Tentativas e apelido salvos no Firestore em `usuarios/{uid}/tentativas`, com **login anônimo** e regras de segurança | `data/ProgressoRepository*.kt`, `firestore.rules` |
| CRUD do usuário | Editar apelido, excluir conta (apaga tentativas, documento e o usuário anônimo) | `TelaMenu.kt`, `AppViewModel.kt` |
| Catálogo navegável | Tela "Lições" com busca por assunto, filtro por dificuldade/status, ordenação (+ testes unitários) | `TelaLicoes.kt`, `filtro/FiltroLicoes.kt`, `test/.../FiltroLicoesTest.kt` |
| API externa | Tela "Materiais complementares" que lista repositórios do GitHub via **Retrofit** | `data/remote/`, `GithubScreen.kt`, `GithubRepositoriesSection.kt` |
| Navegação | Navigation Compose com bottom bar de 3 abas e rota `licao/{id}` | `DailyDevApp.kt`, `navegacao/Rotas.kt` |

---

## 3. Requisitos da fase atual

| Requisito | Responsável | Status | Resumo |
|-----------|-------------|--------|--------|
| Arquitetura **MVVM** | Igor | ⚠️ **Parcial** | Existem ViewModels, mas há lógica de negócio e acesso a dados na UI, um ViewModel "faz-tudo" e o modelo de domínio depende do Compose |
| Padrão **UI State** | Melqui | ⚠️ **Parcial** | Só a tela de Lição tem um `UiState` de verdade. Home/Lições/Menu usam 5 `StateFlow` soltos + um objeto mutável; GitHub usa `remember` dentro do componente |
| Injeção de dependência com **Koin** | Ludmilla | ❌ **Não iniciado** | Koin não está nas dependências. Hoje a "injeção" é por parâmetro padrão no construtor e `object` singleton |
| Persistência com **Room** | Victor | ❌ **Não iniciado** | Room não está nas dependências. Toda persistência é Firestore (remoto) |

### 3.1 MVVM — o que tem e o que falta (Igor)

**Já tem**
- `AppViewModel` com `StateFlow` e `viewModelScope`.
- `LicaoViewModel` com estado da lição.
- Repositórios por interface (`LicaoRepository`, `ProgressoRepository`).

**Problemas encontrados**
1. **Um ViewModel para o app inteiro** (`AppViewModel`) atende Home, Lições, Menu e Lição. Cada tela deveria ter o seu (`HomeViewModel`, `LicoesViewModel`, `MenuViewModel`, `GithubViewModel`).
2. **Regra de negócio dentro de Composables:**
   - `TelaPrincipal.kt:47` e `TelaMenu.kt:69` calculam "lições dominadas" (≥ 70%) **duplicado**.
   - `TelaMenu.kt:67` calcula lições feitas; `TelaMenu.kt:73` converte nível → texto.
   - `TelaLicoes.kt:49` chama `aplicarFiltro(...)` a cada recomposição.
3. **Acesso a dados direto na UI:** `GithubRepositoriesSection.kt` cria o `GithubRepository` com `remember { }`, faz a chamada de rede num `LaunchedEffect` e trata `HttpException`/`IOException` dentro do Composable. Isso é papel de um `GithubViewModel`.
4. **`MainActivity` faz uma chamada à API do GitHub** só para log (`MainActivity.kt:26-54`). É código de teste que ficou; deve ser removido.
5. **Modelo de domínio depende do Compose:** `Usuario.nome` usa `mutableStateOf` (`model/Usuario.kt:16`). O `model` não deveria importar `androidx.compose`.
6. **ViewModel expõe objeto mutável:** `val usuario = Usuario(...)` é público e as telas leem `usuario.historico` e `usuario.nome` diretamente. Como `historico` é uma `List` comum (não observável), a tela só atualiza "por sorte", quando outro `StateFlow` muda junto.
7. **Eventos de UI por retorno/callback:** `concluirLicao()` devolve a próxima lição de forma síncrona e `excluirConta(aoTerminar)` recebe callback; o `Toast` e a navegação ficam no `DailyDevApp`. O ideal é o ViewModel expor estado/eventos (ex.: `SharedFlow`/`Channel` de efeitos) e a tela reagir.
8. **`LicaoViewModel` recebe a `Licao` inteira** pela factory (`viewModel { LicaoViewModel(licao) }`), e a lição é buscada no catálogo do `AppViewModel` (`DailyDevApp.kt:117`). O certo é a rota levar o **id** e o `LicaoViewModel` buscar no repositório (via `SavedStateHandle`).
9. **Dependência circular entre `LicaoViewModel` e as Etapas:** cada `EtapaLicao` recebe o ViewModel e chama `vm.mudarEtapa(...)`; o ViewModel chama a etapa. As etapas deveriam ser puras: receber dados e **devolver** a próxima etapa (`fun avancar(): EtapaLicao?`), sem conhecer o ViewModel.

### 3.2 UI State — o que tem e o que falta (Melqui)

**Já tem (bom exemplo a seguir):** `LicaoUiState` como `sealed interface` com `Explicacao`, `QuestaoAtual` e `Resultado`.

**Falta**
- **Home:** juntar `catalogoLicoes`, `proximaLicao`, `carregando`, `erro` e dados do usuário num único `HomeUiState` (ex.: `sealed interface { Carregando; Erro(msg); Sucesso(nome, nivel, streak, xp, historicoRecente, proximaLicao) }`).
- **Lições:** `LicoesUiState(filtro, licoesPorAssunto, carregando)` com a lista **já filtrada** pelo ViewModel.
- **Menu:** `MenuUiState(nome, email, nivel, licoesFeitas, licoesDominadas, excluindo)`.
- **GitHub:** `GithubUiState = Carregando | Erro(msg) | Vazio | Sucesso(repos)` — hoje são 3 `mutableStateOf` soltos.
- Usar `collectAsStateWithLifecycle()` em vez de `collectAsState()`.
- O `UiState` deve conter só **dados imutáveis** (`data class`/`List`), nunca o `Usuario` mutável.

### 3.3 Koin — o que falta (Ludmilla)

Hoje cada classe cria as próprias dependências (é o acoplamento mais forte do projeto):

| Onde | Acoplamento |
|------|-------------|
| `AppViewModel.kt:21-23` | `= LicaoRepositoryFirestore()`, `= ProgressoRepositoryFirestore()`, `= RecomendadorAdaptativo()` |
| `LicaoRepositoryFirestore`, `ProgressoRepositoryFirestore` | `= FirebaseFirestore.getInstance()`, `= FirebaseAuth.getInstance()` |
| `GithubRepository` | `= RetrofitInstance.api` (singleton `object`) |
| `GithubRepositoriesSection.kt` | `remember { GithubRepository() }` dentro da UI |
| `MainActivity.kt:26` | `GithubRepository()` |
| `DailyDevApp.kt` / `LicaoScreen.kt` | `viewModel()` / `viewModel { LicaoViewModel(licao) }` |

**Passos**
1. Adicionar `io.insert-koin:koin-android` e `koin-androidx-compose` no `libs.versions.toml`.
2. Criar `DailyDevApplication : Application` com `startKoin { androidContext(...); modules(...) }` e registrar no `AndroidManifest.xml`.
3. Criar módulos em `di/`:
   - `firebaseModule`: `single { FirebaseFirestore.getInstance() }`, `single { FirebaseAuth.getInstance() }`
   - `networkModule`: `single { Retrofit... }`, `single { get<Retrofit>().create(GithubApi::class.java) }`
   - `databaseModule` (Room, junto com o Victor)
   - `repositoryModule`: `single<LicaoRepository> { ... }`, `single<ProgressoRepository> { ... }`, `single { GithubRepository(get()) }`
   - `domainModule`: `factory<MotorRecomendacao> { RecomendadorAdaptativo() }`
   - `viewModelModule`: `viewModel { HomeViewModel(get(), get(), get()) }` etc.
4. Remover **todos** os valores padrão nos construtores (`= ...getInstance()`) e o `object RetrofitInstance`.
5. Nas telas: `koinViewModel()`.
6. Bônus que mostra o valor do DI: trocar `LicaoRepositoryFirestore` ↔ `LicaoRepositoryLocal` ou `RecomendadorAdaptativo` ↔ `RecomendadorSimples` mudando **uma linha** no módulo (atende o RNF02).

### 3.4 Room — o que falta (Victor)

Sugestão de papel do Room: **fonte local da verdade (offline-first)**, com o Firestore como sincronização/backup.

1. Adicionar `androidx.room:room-runtime`, `room-ktx`, `room-compiler` (via **KSP**) e o plugin KSP.
2. **Entities** (separadas dos modelos de domínio, com mappers `toDomain()`/`toEntity()`):
   - `AssuntoEntity`, `LicaoEntity`, `QuestaoEntity` (FK para lição) → cache do catálogo
   - `TentativaEntity` → histórico do aluno
   - `UsuarioEntity` (apelido, nível, XP, streak, última data de estudo)
   - `PontuacaoConteudoEntity(assuntoId, pontuacao 0–100)` → **perfil de habilidades da proposta (RF04/RF05)**
3. **DAOs** retornando `Flow<...>` (assim as telas atualizam sozinhas quando o banco muda — resolve o problema do `historico` não observável).
4. `DailyDevDatabase : RoomDatabase` e um seed inicial usando os dados do `LicaoRepositoryLocal` (as 20 lições já escritas).
5. Repositórios passam a ler do Room; o Firestore vira fonte remota (ex.: `LicaoRepositoryImpl(dao, firestoreDataSource)`).

---

## 4. Requisitos da proposta (RF/RNF) × implementação

| Req. | Descrição | Status | O que falta |
|------|-----------|--------|-------------|
| **RF01** | Login com e-mail e senha | ❌ | Hoje é **login anônimo**. `Usuario` tem `email = "aluno@dailydev.com"` e `senhaHash = "123"` fixos (`AppViewModel.kt:26`). Falta tela de login/cadastro (Firebase Auth e-mail/senha) e a criação do personagem (nick, acessório, trilha) do protótipo |
| **RF02** | Questionário de nivelamento | ❌ | Não existe. Falta tela de quiz inicial que gere a pontuação inicial por conteúdo |
| **RF03** | Feed adaptativo com explicação + exercício e **correção instantânea** | ⚠️ | Recomendação ✔, explicação + questões ✔. Falta: **feedback na hora** de cada questão (hoje só mostra o resultado no fim), escolha pelo **conteúdo de menor pontuação** (o algoritmo atual é um score diferente), **dica** |
| **RF04** | Pontuação recalculada e revisão do que errou | ⚠️ | Não há pontuação 0–100 persistida; só uma média de aproveitamento calculada na hora. O adaptativo repete lições com nota < 70% (até 3 vezes), mas **não há fila de revisão "3 lições à frente"** |
| **RF05** | Painel com pontuação por conteúdo e streak | ⚠️ | Home mostra histórico e "lições dominadas". **Streak é texto fixo `"7 dias"`** (`TelaPrincipal.kt:114`). Pontuação por conteúdo não aparece em lugar nenhum |
| **RF06** | Catálogo com texto, **trecho de código**, exercício, conteúdo e nível | ⚠️ | Catálogo ✔ (Firestore + 20 lições locais). Falta o campo **trecho de código** em `Licao`/`Questao` (o protótipo mostra código na questão) |
| **RF07** | Níveis Estagiário/Júnior/Pleno/Sênior e XP | ❌ | Não há XP. `NivelUsuario` é Iniciante/Intermediário/Avançado e **nunca muda** (sempre `INICIANTE`). Faltam XP por lição, barra "69/150" e a progressão de nível |
| **RNF01** | Android nativo, Kotlin, API 26+ | ✅ | `minSdk = 24` (atende 26+) |
| **RNF02** | Motor isolado por interface (Strategy) | ✅ | `MotorRecomendacao` + 2 implementações. Com Koin a troca fica em 1 linha |
| **RNF03** | Próxima lição em < 1 s | ✅ provável | Cálculo em memória sobre ~20 lições; não há medição/teste. Sugestão: teste unitário de tempo |

### Itens do protótipo que não estão nos RFs e também faltam

- Aba **Testes** (teste de nível com cronômetro: Júnior/Pleno/Sênior).
- Aba **Loja** + moedas (Poção de EXP, Dicas, Visuais) — **confirmar se entra**, pois o documento diz que a gamificação será "sem economias virtuais".
- Menu com Perfil, Configurações, Comunidade, Amigos, **Tema**, **Sair**.
- Personagem (avatar com acessório e trilha).

### Itens implementados que **não** estavam na proposta

- Tela de materiais complementares (GitHub API + Retrofit).
- Busca/filtro/ordenação do catálogo de lições.
- Editar apelido e excluir conta.

---

## 5. Acoplamentos e sugestões de desacoplamento (visão geral)

### 5.1 Mapa de acoplamento atual

```
MainActivity ──cria──> GithubRepository ──> RetrofitInstance (object)
     │
DailyDevApp ──viewModel()──> AppViewModel ──cria──> LicaoRepositoryFirestore ──> FirebaseFirestore.getInstance()
     │                          │          └─cria──> ProgressoRepositoryFirestore ──> FirebaseAuth.getInstance()
     │                          │          └─cria──> RecomendadorAdaptativo
     │                          └── val usuario (mutável, com mutableStateOf do Compose)
     ├── TelaPrincipal(usuario)  ← calcula regra de negócio
     ├── TelaLicoes(historico)   ← chama aplicarFiltro
     ├── TelaMenu(usuario)       ← calcula regra de negócio
     ├── LicaoScreen ──viewModel{ LicaoViewModel(licao) }  ⇄  EtapaLicao (dependência circular)
     └── GithubScreen ──> GithubRepositoriesSection ──remember──> GithubRepository (rede dentro da UI)
```

### 5.2 Lista priorizada

| # | Acoplamento | Por que é ruim | Como desacoplar | Quem |
|---|-------------|----------------|-----------------|------|
| 1 | Construtores com `= XxxFirestore()` / `getInstance()` / `object RetrofitInstance` | Impossível testar com fakes; trocar implementação exige editar a classe | Koin + injeção por construtor | Ludmilla |
| 2 | `GithubRepositoriesSection` faz rede dentro do Composable | UI conhece Retrofit/HTTP; refaz a requisição ao recompor/rotacionar | `GithubViewModel` + `GithubUiState` | Igor / Melqui |
| 3 | `AppViewModel` único para tudo | Classe cresce sem limite; telas recebem estado que não usam | Um ViewModel por tela + repositórios compartilhados (singletons do Koin) | Igor |
| 4 | `Usuario` com `mutableStateOf` e histórico mutável interno | Domínio depende do Compose; estado não observável; difícil persistir | `Usuario` vira `data class` imutável; histórico vem de `Flow` do repositório (Room) | Igor / Victor |
| 5 | Regras de negócio duplicadas nas telas (dominadas, filtro, nível→texto) | Duplicação e lógica difícil de testar | Mover para ViewModel ou para funções/casos de uso do domínio (ex.: `CalcularEstatisticasUseCase`) | Igor / Melqui |
| 6 | `LicaoViewModel` ⇄ `EtapaLicao` | Dependência circular; etapas não são testáveis isoladamente | Etapas puras que devolvem a próxima etapa; ViewModel só aplica | Igor |
| 7 | Lição passada inteira para o `LicaoViewModel`, buscada no catálogo do `AppViewModel` | Tela de lição depende do ViewModel da Home; quebra ao abrir direto pela rota | Rota com id → `SavedStateHandle` → `LicaoRepository.obterLicaoPorId` | Igor / Ludmilla |
| 8 | DTOs com `@SerializedName` (Gson) em `model/` (`GithubRepo`, `RepoSearchResponse`) | Domínio acoplado à biblioteca de JSON | Mover para `data/remote/dto` e mapear para um modelo de domínio | Qualquer |
| 9 | Mapeamento Firestore→domínio dentro do repositório | Repositório mistura fonte e conversão | Separar em `datasource` + `mapper` (casa bem com Room: Firestore → Entity → Domain) | Victor |
| 10 | `Toast` e navegação dentro dos callbacks do `DailyDevApp` | Lógica de resultado na camada de navegação | ViewModel emite eventos (`SharedFlow<UiEvent>`); a tela coleta e mostra | Melqui |
| 11 | Identidade do usuário inconsistente | `Usuario.id` é `UUID.randomUUID()` a cada abertura; o Firestore usa o `uid` do Auth | Um único id vindo da autenticação (RF01) | — |
| 12 | Código morto/de teste | `MainActivity` chamando GitHub para log; `LicaoRepositoryLocal` e `RecomendadorSimples` sem uso | Remover o log; usar o Local como seed do Room e o Simples em testes/Koin | — |

### 5.3 Estrutura de pacotes sugerida

```
com.pdm.dailydev
├── DailyDevApplication.kt          (startKoin)
├── di/                             (módulos Koin)
├── domain/
│   ├── model/                      (Licao, Questao, Assunto, Tentativa, Usuario — sem Compose, sem Gson)
│   ├── repository/                 (interfaces LicaoRepository, ProgressoRepository, ...)
│   └── recomendacao/               (MotorRecomendacao + implementações)
├── data/
│   ├── local/                      (Room: entities, daos, DailyDevDatabase, mappers)
│   ├── remote/firestore/           (data sources do Firestore)
│   ├── remote/github/              (GithubApi, DTOs)
│   └── repository/                 (implementações que combinam local + remoto)
└── ui/
    ├── home/        (HomeScreen, HomeViewModel, HomeUiState)
    ├── licoes/      (LicoesScreen, LicoesViewModel, LicoesUiState)
    ├── licao/       (LicaoScreen, LicaoViewModel, LicaoUiState, etapas/)
    ├── menu/        (MenuScreen, MenuViewModel, MenuUiState)
    ├── github/      (GithubScreen, GithubViewModel, GithubUiState)
    ├── components/  navegacao/  theme/
```

---

## 6. Ordem sugerida de trabalho (para não gerar conflito entre os 4)

1. **Victor (Room)** e **Ludmilla (Koin)** podem começar em paralelo: Room cria entities/DAOs/database; Koin cria `Application`, módulos de Firebase/Retrofit/repositórios e remove os `getInstance()` dos construtores.
2. **Igor (MVVM)** quebra o `AppViewModel` em ViewModels por tela, cria o `GithubViewModel`, tira `mutableStateOf` do `Usuario` e corrige `LicaoViewModel`/Etapas.
3. **Melqui (UI State)** define um `XxxUiState` por tela (seguindo o modelo do `LicaoUiState`) e adapta as telas para receber só o `uiState` + lambdas de eventos.
4. Integração final: Ludmilla registra os novos ViewModels no `viewModelModule`; Victor liga os repositórios ao Room via Koin.

> Os passos 2 e 3 mexem nos mesmos arquivos (`ui/`). Vale combinar: Igor cria o ViewModel com um `StateFlow<XxxUiState>` e Melqui define o conteúdo do `UiState` e ajusta a tela — tela por tela, para os PRs não se cruzarem.

### Depois desta fase (funcionalidades da proposta)

Por impacto na ideia central do app:
1. Pontuação 0–100 por conteúdo + recomendação pelo menor score + revisão agendada (RF03/RF04) — **é o diferencial do app**.
2. Feedback imediato por questão + XP (RF03/RF07).
3. Streak real e painel por conteúdo (RF05).
4. Login e-mail/senha + questionário de nivelamento (RF01/RF02).
5. Níveis Estagiário→Sênior e teste de nível; loja só se a equipe confirmar.
