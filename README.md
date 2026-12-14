# AcademiaDev com Clean Architecture

Protótipo em linha de comando da plataforma de cursos AcademiaDev, feito para o desafio da disciplina de APIs e Microsserviços (IFSP Guarulhos). O foco é a regra de negócio organizada em camadas, seguindo a Clean Architecture: o domínio e os casos de uso não sabem que existem console, CSV ou estruturas de dados em memória.

Dupla: Fabio Henrique Baptista Lopes e Guilherme Barroso Costa

## Como rodar

Precisa de JDK 17 ou mais novo e Maven 3.9.

```
mvn package
java -jar target/academiadev.jar
```

O `mvn package` já roda os testes. Para rodar só os testes: `mvn test`.

O login é só pelo e-mail. Usuários carregados pelo `InitialData`:

| E-mail | Perfil | Plano | Situação inicial |
|---|---|---|---|
| admin@academiadev.com | Administrador | | |
| joao@email.com | Aluno | Basic | 3 matrículas ativas, no limite do plano |
| maria@email.com | Aluno | Premium | 4 matrículas ativas |
| pedro@email.com | Aluno | Basic | 1 matrícula, curso concluído |
| ana@email.com | Aluno | Basic | sem matrículas |

O catálogo começa com 8 cursos (2 inativos) e a fila de suporte com 2 tickets.

## O que o enunciado pede e onde está

| Requisito | Onde está |
|---|---|
| Curso com título único, nível e status; curso inativo não recebe matrícula | `Course`, `CadastrarCursoUseCase`, `Student.enrollIn` |
| Admin e Student com e-mail único | `User`, `Admin`, `Student`, `CadastrarUsuarioUseCase` |
| Plano Basic com até 3 matrículas ativas, Premium ilimitado | `SubscriptionPlan`, `BasicPlan`, `PremiumPlan` |
| Matrícula só se o plano permite, o curso está ativo e o aluno ainda não está nele | `Student.enrollIn`, `MatricularAlunoUseCase` |
| Progresso de 0 a 100% | `Enrollment.updateProgress`, `AtualizarProgressoUseCase` |
| Cancelar matrícula liberando a vaga | `Enrollment.cancel`, `CancelarMatriculaUseCase` |
| Tickets em fila FIFO; qualquer usuário abre, só admin atende | `SupportTicketQueue`, `AbrirTicketUseCase`, `AtenderTicketUseCase` |
| Admin ativa ou inativa cursos e muda o plano de alunos | `AlterarStatusCursoUseCase`, `AlterarPlanoAlunoUseCase` |
| Cursos de um nível, em ordem alfabética | `GerarRelatorioCursosPorNivelUseCase` |
| Instrutores únicos de cursos ativos (`Set`) | `GerarRelatorioInstrutoresAtivosUseCase` |
| Alunos agrupados por plano | `GerarRelatorioAlunosPorPlanoUseCase` |
| Média geral de progresso | `GerarRelatorioMediaProgressoUseCase` |
| Aluno com mais matrículas ativas (`Optional<Student>`) | `GerarRelatorioAlunoComMaisMatriculasUseCase` |
| Exportação CSV com colunas escolhidas, por Reflection | `GenericCsvExporter`, `ExportacaoConsoleController` |
| Menus de admin, de aluno e gerais; login por e-mail | `ConsoleController` e os controllers de `infrastructure.ui` |
| Dados iniciais na camada externa | `InitialData` |
| Injeção de dependência manual | `Main.criarAplicacao` |

## Camadas e pacotes

| Pacote | Círculo da Clean Architecture | O que tem |
|---|---|---|
| `domain.entities` | Entities | `Course`, `User`, `Admin`, `Student`, `SubscriptionPlan`, `BasicPlan`, `PremiumPlan`, `Enrollment`, `SupportTicket` |
| `domain.enums` | Entities | `DifficultyLevel`, `CourseStatus` |
| `domain.exceptions` | Entities | `BusinessException`, `EnrollmentException` |
| `application.usecases` | Use Cases | 21 casos de uso, um por classe, todos com `execute(...)` |
| `application.repositories` | Use Cases | `CourseRepository`, `UserRepository`, `EnrollmentRepository`, `SupportTicketQueue` (interfaces) |
| `application.exceptions` | Use Cases | `NotFoundException` |
| `infrastructure.persistence` | Interface Adapters | `CourseRepositoryEmMemoria`, `UserRepositoryEmMemoria`, `EnrollmentRepositoryEmMemoria`, `SupportTicketQueueEmMemoria` |
| `infrastructure.ui` | Interface Adapters | `ConsoleController`, `ConsoleView`, `ConsoleInput` e um controller para cada menu |
| `infrastructure.utils` | Interface Adapters | `GenericCsvExporter` |
| `main` | Frameworks & Drivers | `Main` (raiz de composição) e `InitialData` |

Todos os pacotes ficam dentro de `academiadev`.

## Diagramas

Os diagramas estão em `docs/`, escritos em PlantUML e exportados em PNG e SVG.

O **diagrama de classes** ([SVG](docs/diagrama-classes.svg), [PNG](docs/diagrama-classes.png), [fonte](docs/diagrama-classes.puml)) mostra as 60 classes de `src/main` com atributos, métodos e relações. A cor de cada bloco é a camada: azul para `main`, verde para `infrastructure`, rosa para `application` e amarelo para `domain`. Ele foi conferido contra o código por script: as classes, os campos, os métodos (com o número de parâmetros) e as relações batem nos dois sentidos.

O **diagrama de camadas** resume as dependências entre pacotes. Cada seta é um `import` que existe no código:

![Camadas e Regra da Dependência](docs/diagrama-camadas.png)

Para gerar de novo: `java -jar plantuml.jar -tsvg docs/*.puml`, e o mesmo com `-tpng` para o PNG. O layout `smetana` vem embutido no PlantUML, então não precisa de Graphviz.

## Justificativa de design

### A Regra da Dependência

A regra diz que as dependências de código só podem apontar para dentro: o círculo de dentro não conhece nada do círculo de fora. Aqui isso quer dizer `main → infrastructure → application → domain`, e nunca o contrário.

| Camada | Importa | Nunca importa |
|---|---|---|
| `domain` | só `java.lang` e `java.util` | `application`, `infrastructure`, `main` |
| `application` | `domain` | `infrastructure`, `main`, `java.io`, `java.lang.reflect` |
| `infrastructure` | `application`, `domain` | `main` |
| `main` | todas as camadas | ninguém importa `main` |

A fronteira mais delicada é a da persistência. Num desenho em camadas comum, o caso de uso chamaria o repositório concreto e passaria a depender dele, uma seta para fora. Aqui a interface `CourseRepository` mora em `application.repositories`, junto de quem a usa, e `CourseRepositoryEmMemoria` fica na `infrastructure` e a implementa. Na execução o caso de uso chama o repositório; no código é o repositório que depende da aplicação. Essa inversão de dependência é o que deixa o fluxo atravessar a fronteira sem quebrar a regra.

A regra não depende de disciplina: o `ArquiteturaTest` usa ArchUnit e quebra o build se alguém a violar. São 7 verificações:

1. as camadas só são acessadas pelas camadas de fora (`domain` por `application`, `infrastructure` e `main`; `application` por `infrastructure` e `main`; `infrastructure` só por `main`; `main` por ninguém);
2. o domínio só depende do próprio domínio, de `java.lang` e de `java.util`;
3. a aplicação não usa `java.lang.reflect` nem `java.io`;
4. o `GenericCsvExporter` fica em `infrastructure.utils` e só é usado pela infraestrutura e pelo `main`;
5. tudo em `application.repositories` é interface;
6. as classes `*EmMemoria` ficam em `infrastructure.persistence`;
7. os casos de uso ficam em `application.usecases` e só têm campos `final` (recebem tudo pelo construtor).

Para conferir que o teste pega violação de verdade, criei de propósito uma classe no domínio que importava `CourseRepository`. O `ArquiteturaTest` falhou em duas regras; depois a classe foi apagada.

### Injeção de dependência no Main

`Main.criarAplicacao` é a raiz de composição: o único lugar do sistema que conhece as classes concretas e liga umas às outras. Não há framework; é injeção manual pelo construtor.

```java
public static ConsoleController criarAplicacao(Scanner scanner, PrintStream out) {
    CourseRepository courseRepository = new CourseRepositoryEmMemoria();
    UserRepository userRepository = new UserRepositoryEmMemoria();
    EnrollmentRepository enrollmentRepository = new EnrollmentRepositoryEmMemoria();
    SupportTicketQueue ticketQueue = new SupportTicketQueueEmMemoria();

    MatricularAlunoUseCase matricularAluno =
            new MatricularAlunoUseCase(userRepository, courseRepository, enrollmentRepository);
    // os outros 20 casos de uso são criados do mesmo jeito

    new InitialData(cadastrarCurso, cadastrarUsuario, matricularAluno, atualizarProgresso, abrirTicket).carregar();

    ConsoleView view = new ConsoleView(out);
    ConsoleInput input = new ConsoleInput(scanner, view);
    // cada controller recebe só os casos de uso de que precisa
    return new ConsoleController(view, input, autenticarUsuario, admin, aluno, InitialData.USUARIOS_DE_TESTE);
}
```

O que isso garante:

* As variáveis são declaradas pelo tipo da interface (`CourseRepository courseRepository = new CourseRepositoryEmMemoria()`). Daí para dentro, ninguém sabe qual implementação está rodando.
* Casos de uso e controllers recebem as dependências no construtor e as guardam em campos `final`. Nenhum deles faz `new` de algo da infraestrutura, e não há singletons estáticos.
* Trocar a persistência por um banco seria escrever `CourseRepositoryJdbc implements CourseRepository` na `infrastructure.persistence` e mudar uma linha no `Main`. Domínio, casos de uso e testes ficariam como estão.
* `criarAplicacao` recebe o `Scanner` e o `PrintStream`, então o teste de ponta a ponta monta a aplicação inteira com uma entrada roteirizada, sem tocar no console de verdade.
* O `InitialData` carrega os dados passando pelos casos de uso (`CadastrarCursoUseCase`, `MatricularAlunoUseCase` e outros), não escrevendo direto nos repositórios. Assim os dados iniciais obedecem às mesmas regras: as 3 matrículas do João, por exemplo, passam pela checagem do plano Basic.

### Domínio puro

O pacote `domain` só importa `java.lang` e `java.util`: nada de anotações, framework, arquivo, console ou Reflection (é a regra 2 do `ArquiteturaTest`). E as regras de negócio moram nas entidades, não espalhadas pelos casos de uso:

```java
public Enrollment enrollIn(Course course, List<Enrollment> currentEnrollments) {
    Validation.requireNonNull(course, "Informe o curso da matrícula.");
    if (!course.isActive()) {
        throw new EnrollmentException("O curso '" + course.getTitle() + "' está inativo e não aceita novas matrículas.");
    }
    List<Enrollment> activeEnrollments = currentEnrollments.stream()
            .filter(enrollment -> enrollment.belongsTo(this) && enrollment.isActive())
            .toList();
    if (activeEnrollments.stream().anyMatch(enrollment -> enrollment.isFor(course))) {
        throw new EnrollmentException("Você já está matriculado no curso '" + course.getTitle() + "'.");
    }
    if (!canEnroll(activeEnrollments.size())) {
        throw new EnrollmentException("O plano " + subscriptionPlan.getName() + " permite "
                + subscriptionPlan.describeLimit() + ". Cancele uma matrícula ou mude de plano.");
    }
    return new Enrollment(this, course);
}
```

* `Student.canEnroll` pergunta ao plano. `BasicPlan` permite enquanto houver menos de 3 matrículas ativas e `PremiumPlan` sempre permite. É polimorfismo, sem `if (plano == BASIC)`; um plano novo seria só mais uma subclasse.
* O construtor de `Enrollment` é visível só dentro do pacote, então a única forma de criar uma matrícula é `Student.enrollIn`, que aplica as três regras.
* `Enrollment.updateProgress` recusa valores fora de 0 a 100 e matrícula cancelada; `Course.changeStatus` recusa o status que o curso já tem; `User.ensureIsAdmin` recusa quem não é administrador.
* As exceções de regra (`BusinessException` e `EnrollmentException`) ficam em `domain.exceptions` e trazem mensagens prontas para o usuário.
* Por não depender de nada, o domínio é testado só com `new`: são 49 testes que rodam sem repositório, sem console e sem dados iniciais.

### Casos de uso

Cada caso de uso é uma classe com um método `execute`. Ele recebe dados simples da interface (e-mail, título, número), busca as entidades pelas interfaces de repositório, entrega a decisão para a entidade e salva o resultado:

```java
public Enrollment execute(String studentEmail, String courseTitle) {
    Student student = Buscas.aluno(userRepository, studentEmail);
    Course course = Buscas.curso(courseRepository, courseTitle);
    Enrollment enrollment = student.enrollIn(course, enrollmentRepository.findByStudent(student));
    enrollmentRepository.save(enrollment);
    return enrollment;
}
```

* Os relatórios usam a Stream API dentro dos casos de uso, como o enunciado pede: o caso de uso pede `findAll()` ao repositório e aplica `filter`, `sorted`, `map` com `TreeSet`, `groupingBy`, `average` ou `max`.
* Os casos de uso que mudam estado em nome do admin (`AlterarStatusCursoUseCase`, `AlterarPlanoAlunoUseCase`, `AtenderTicketUseCase`) checam `ensureIsAdmin`. A permissão não depende só de o menu esconder a opção.
* `NotFoundException` fica em `application.exceptions` porque "não achei esse e-mail" é um problema de busca, da aplicação, e não uma regra do domínio. Ela estende `BusinessException`, então a interface trata as duas do mesmo jeito.

### Detalhes isolados na infraestrutura

**Persistência em memória.** As quatro classes de `infrastructure.persistence` implementam as interfaces da aplicação: `LinkedHashMap` por título e por e-mail para cursos e usuários (mantém a ordem de cadastro), `ArrayList` para matrículas e `ArrayDeque` para a fila de tickets (`addTicket` põe no fim, `nextTicket` tira do começo, por isso é FIFO). Fora da persistência, só o `Main` conhece essas classes. Os testes dos casos de uso nem as usam: rodam com dublês próprios em `src/test/.../application/fakes`, o que prova que os casos de uso funcionam com qualquer implementação das portas.

**CSV por Reflection.** O `GenericCsvExporter` fica em `infrastructure.utils`. Ele lê os campos da classe com `getDeclaredFields`, incluindo os da superclasse (um `Student` exporta também `name` e `email`, que vêm de `User`), aceita os nomes de coluna sem diferenciar maiúsculas e escapa vírgulas e aspas. A aplicação não sabe que ele existe (regras 3 e 4 do `ArquiteturaTest`). Quem junta as duas pontas é o controller da interface, exatamente como o enunciado descreve: ele chama o caso de uso, recebe a lista e a entrega ao exportador.

```java
new OpcaoDeMenu("Cursos (todos)", () -> exportar(Course.class, listarCursos.execute())),

private void exportar(Class<?> tipo, List<?> dados) {
    view.titulo("Colunas disponíveis em " + tipo.getSimpleName() + ": " + String.join(", ", exporter.availableColumns(tipo)));
    String resposta = input.lerTexto("Colunas desejadas, separadas por vírgula");
    List<String> colunas = Arrays.stream(resposta.split(","))
            .map(String::trim)
            .filter(coluna -> !coluna.isEmpty())
            .toList();
    view.csv(exporter.export(dados, tipo, colunas));
}
```

**Console.** `ConsoleView` só escreve, `ConsoleInput` só lê e cada controller de menu traduz a opção escolhida numa chamada de caso de uso. Nenhuma classe da interface altera uma entidade direto: `updateProgress`, `cancel`, `changeStatus`, `changePlan` e `enrollIn` só são chamados de dentro dos casos de uso. Os casos de uso lançam `BusinessException` ou uma subclasse; o `Menu` captura, mostra `Erro: <mensagem>` e volta ao menu.

### Decisões de regra

Pontos que o enunciado deixa em aberto e como ficaram:

* Cancelar uma matrícula não apaga o registro: ela é marcada como inativa. Sai do limite do plano, da consulta do aluno, da média de progresso e da contagem do relatório. Rematricular no mesmo curso cria uma matrícula nova, com 0%.
* Mudar um aluno de Premium para Basic não cancela matrículas. Se ele tiver mais de 3, só fica impedido de abrir novas até ficar abaixo do limite.
* Inativar um curso bloqueia novas matrículas, mas não mexe nas que já existem; o progresso delas continua podendo ser atualizado.
* O relatório de cursos por nível mostra ativos e inativos, porque é uma visão do admin. O catálogo mostra só os ativos.
* A média de progresso considera só matrículas ativas e vale 0 quando não há nenhuma.
* No empate do aluno com mais matrículas ativas, vence o primeiro em ordem alfabética, para o resultado não depender da ordem do mapa.
* As ordenações usam `Collator` de português, para acentos não jogarem um título para o fim da lista.
* O e-mail é guardado e buscado em minúsculas e sem espaços nas pontas, então `JOAO@email.com` também entra.

### Onde me afastei do livro

* O Uncle Bob recomenda que os dados cruzem as fronteiras como estruturas simples (modelos de requisição e resposta), não como entidades. O enunciado pede que os casos de uso devolvam `List<Course>` e `Optional<Student>`, então eles devolvem entidades. Para conter o risco, a interface só lê essas entidades pelos getters, e toda alteração passa por um caso de uso, como descrito acima.
* Não há um presenter separado: a `ConsoleView` formata as entidades direto. Num sistema maior, um presenter converteria a resposta do caso de uso num modelo de tela.

## Testes

`mvn test` roda 131 testes, todos passando:

| Camada | Testes | O que cobrem |
|---|---|---|
| Domínio | 49 | regras das entidades e dos planos, só com `new` |
| Casos de uso | 49 | cada caso de uso, com dublês das portas (`application/fakes`) |
| Persistência | 9 | os quatro repositórios em memória, incluindo a ordem FIFO |
| CSV | 8 | colunas dinâmicas, campos herdados, escape e erros de coluna |
| Console | 9 | a aplicação inteira de ponta a ponta, com entrada roteirizada |
| Arquitetura | 7 | a Regra da Dependência, com ArchUnit |

Os testes de domínio e de casos de uso não importam nada de `infrastructure` nem de `main`.

## Referências

* Robert C. Martin. *The Clean Architecture*. The Clean Code Blog, 13 ago. 2012. https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html
* Robert C. Martin. *Arquitetura Limpa: o guia do artesão para estrutura e design de software*. Alta Books, 2019.
* Otávio Lemos. Aula sobre Clean Architecture e exemplos do canal do professor, indicados na disciplina.
* Enunciado do desafio "Plataforma de Cursos Online AcademiaDev", disciplina de APIs e Microsserviços, IFSP Guarulhos.
