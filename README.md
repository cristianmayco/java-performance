# Java Performance Benchmarks

Este projeto demonstra o impacto de pequenas otimizações em Java 8 através de benchmarks precisos usando JMH (Java Microbenchmark Harness).

## Estrutura do Projeto

- **StringConcatenationBenchmark**: Comparação entre concatenação de strings e StringBuilder
- **ListPerformanceBenchmark**: Comparação entre ArrayList e LinkedList para diferentes operações
- **BoxingUnboxingBenchmark**: Demonstra o impacto do boxing/unboxing de tipos primitivos
- **LoopVsStreamBenchmark**: Comparação entre loops tradicionais e Streams API
- **ArrayOptimizationBenchmark**: Otimizações de acesso a arrays e estruturas bidimensionais

## Como Executar

### Executar todos os benchmarks:
```bash
./run-benchmarks.sh
```

### Executar benchmark específico:
```bash
mvn clean compile
mvn exec:java -Dexec.args="com.example.performance.NomeDoBenchmark"
```

## Benchmarks Implementados

### 1. StringConcatenationBenchmark
**Cenário**: Concatenação de múltiplas strings

**Comparações**:
- `stringConcatenation()`: Concatenação simples com operador `+`
- `stringBuilder()`: Uso de StringBuilder (sofre realocações internas)
- `stringBuilderWithCapacity()`: StringBuilder com capacidade inicial definida (sem realocações)

**Benchmarks que Demonstram o Problema:**
- `stringBuilder()` vs `stringBuilderWithCapacity()` mostram o impacto das realocações internas!

**Como Funciona na JVM**:

- **Concatenação com `+`**: A JVM cria um novo objeto String a cada operação. Como Strings são imutáveis, cada `result += word` resulta em:
  1. Criação de um novo array de char com tamanho `result.length + word.length`
  2. Cópia do conteúdo de `result` para o novo array
  3. Cópia do conteúdo de `word` para o novo array
  4. Criação de um novo objeto String
  5. O objeto String anterior vira elegível para GC
  
  Para N concatenações, isso resulta em O(N²) operações de cópia.

- **StringBuilder**: Mantém um array de char interno que cresce dinamicamente. Quando o buffer está cheio, cria um novo array com capacidade dobrada e copia o conteúdo anterior. Resultado em O(N) operações de cópia amortizada.

- **StringBuilder com capacidade**: Evita as realocações internas do buffer. Se você sabe que vai concatenar 1000 caracteres, alocar o buffer com esse tamanho evita realocações e cópias desnecessárias.

**Exemplo Prático - Concatenação de Logs ou Relatórios:**

```java
// Problema comum: construir relatório sem capacidade definida  
StringBuilder report = new StringBuilder(); // Capacidade inicial = 16 chars
for (String linha : linhasRelatorio) {
    report.append(linha).append("\n"); // Múltiplas realocações!
}
```

Para um relatório com 1000 caracteres, o StringBuilder cresceria:
- Capacidade inicial: 16 chars
- 1ª realocação (17º char): 16 → 34 chars (copia 16)
- 2ª realocação (35º char): 34 → 70 chars (copia 34)  
- 3ª realocação (71º char): 70 → 142 chars (copia 70)
- 4ª realocação (143º char): 142 → 286 chars (copia 142)
- 5ª realocação (287º char): 286 → 574 chars (copia 286)
- 6ª realocação (575º char): 574 → 1150 chars (copia 574)

**Total**: 6 realocações, 1122 caracteres copiados desnecessariamente

**Solução**: `new StringBuilder(1000)` → 0 realocações, 0 cópias

**Resultados dos Benchmarks:**
```
Benchmark                                               (iterations)  Mode  Cnt       Score      Error  Units
StringConcatenationBenchmark.stringBuilder                        10  avgt   10      39,654 ±    0,390  ns/op
StringConcatenationBenchmark.stringBuilder                       100  avgt   10     334,895 ±    2,396  ns/op
StringConcatenationBenchmark.stringBuilder                      1000  avgt   10    3836,772 ±   15,610  ns/op
StringConcatenationBenchmark.stringBuilderWithCapacity            10  avgt   10      28,123 ±    0,118  ns/op
StringConcatenationBenchmark.stringBuilderWithCapacity           100  avgt   10     267,034 ±    1,418  ns/op
StringConcatenationBenchmark.stringBuilderWithCapacity          1000  avgt   10    2723,163 ±   17,781  ns/op
StringConcatenationBenchmark.stringConcatenation                  10  avgt   10      80,665 ±    1,371  ns/op
StringConcatenationBenchmark.stringConcatenation                 100  avgt   10    2424,135 ±   44,826  ns/op
StringConcatenationBenchmark.stringConcatenation                1000  avgt   10  290983,969 ± 5122,414  ns/op
```

**Análise dos Resultados:**
- **Vencedor: StringBuilder com capacidade** - Consistentemente o mais rápido em todos os cenários
- **StringBuilder padrão**: ~29-41% mais lento que StringBuilder com capacidade
- **Concatenação simples**: 75x mais lento (1000 iterações) que StringBuilder com capacidade
- **Diferenças mais dramáticas**: Para 1000 iterações, concatenação simples é ~107x mais lenta que StringBuilder com capacidade

### 2. ListPerformanceBenchmark
**Cenário**: Operações com listas

**Comparações**:
- Acesso aleatório: ArrayList vs LinkedList
- Inserção sequencial: ArrayList vs LinkedList vs ArrayList com capacidade
- Iteração: ArrayList vs LinkedList

**Benchmarks que Demonstram o Problema:**
- `arrayListAddition()` - ArrayList sem capacidade (sofre realocações)
- `arrayListWithCapacityAddition()` - ArrayList com capacidade definida (sem realocações)

Estes dois benchmarks mostram exatamente a diferença de performance entre os cenários!

**Como Funciona na JVM**:

- **ArrayList**: Implementada como array redimensionável. O array interno começa com capacidade 10 e dobra quando necessário.
  - **Acesso**: `get(index)` é O(1) - acesso direto ao array interno
  - **Inserção sem capacidade**: Quando o array está cheio, cria um novo com capacidade 1.5x e copia todos elementos
  - **Com capacidade definida**: Evita realocações se o tamanho for conhecido

**Exemplo Prático - Cenário Comum: Dados do Banco de Dados**

Imagine buscar 200 registros do banco sem definir capacidade inicial. O ArrayList cresceria assim:

```java
List<Usuario> usuarios = new ArrayList<>(); // Capacidade inicial = 10
// Para cada registro do ResultSet...
usuarios.add(usuario); // Vai causar múltiplas realocações!
```

**Sequência de realocações para 200 elementos:**

| Inserção | Capacidade | Ação JVM | Elementos Copiados |
|----------|------------|----------|-------------------|
| 1-10     | 10         | -        | 0                 |
| 11       | 10 → 15    | Realoca  | 10                |
| 16       | 15 → 22    | Realoca  | 15                |
| 23       | 22 → 33    | Realoca  | 22                |
| 34       | 33 → 49    | Realoca  | 33                |
| 50       | 49 → 73    | Realoca  | 49                |
| 74       | 73 → 109   | Realoca  | 73                |
| 110      | 109 → 163  | Realoca  | 109               |
| 164      | 163 → 244  | Realoca  | 163               |

**Resultado para 200 elementos:**
- **Sem capacidade**: 8 realocações, 474 elementos copiados, 44 slots desperdiçados
- **Com capacidade**: `new ArrayList<>(200)` → 0 realocações, 0 cópias, 0 desperdício

**Impacto de Performance:**
- Cada realocação cria novo array e copia TODOS os elementos anteriores
- 474 operações de cópia desnecessárias
- Pressão adicional no Garbage Collector (8 arrays descartados)
- Fragmentação de memória

- **LinkedList**: Implementada como lista duplamente ligada com referências para próximo e anterior.
  - **Acesso**: `get(index)` é O(N) - precisa navegar pela lista desde o início ou fim
  - **Inserção**: O(1) se você tem referência para o nó, mas O(N) para encontrar a posição

- **Cache de CPU**: ArrayList armazena elementos consecutivamente na memória, aproveitando melhor o cache L1/L2. LinkedList tem elementos espalhados, causando mais cache misses.

**Resultados dos Benchmarks:**
```
Benchmark                                               (size)  Mode  Cnt        Score       Error  Units
ListPerformanceBenchmark.arrayListAddition                 100  avgt   10      156,752 ±     0,392  ns/op
ListPerformanceBenchmark.arrayListAddition                1000  avgt   10     2331,279 ±    66,283  ns/op
ListPerformanceBenchmark.arrayListAddition               10000  avgt   10    26318,832 ±    88,617  ns/op
ListPerformanceBenchmark.arrayListIteration                100  avgt   10       29,610 ±     0,033  ns/op
ListPerformanceBenchmark.arrayListIteration               1000  avgt   10      274,283 ±     0,223  ns/op
ListPerformanceBenchmark.arrayListIteration              10000  avgt   10     5607,079 ±    15,590  ns/op
ListPerformanceBenchmark.arrayListRandomAccess             100  avgt   10     3629,587 ±    19,406  ns/op
ListPerformanceBenchmark.arrayListRandomAccess            1000  avgt   10     3636,448 ±    20,151  ns/op
ListPerformanceBenchmark.arrayListRandomAccess           10000  avgt   10     3659,665 ±    28,943  ns/op
ListPerformanceBenchmark.arrayListWithCapacityAddition     100  avgt   10      144,455 ±     1,013  ns/op
ListPerformanceBenchmark.arrayListWithCapacityAddition    1000  avgt   10     2328,627 ±    62,894  ns/op
ListPerformanceBenchmark.arrayListWithCapacityAddition   10000  avgt   10    21175,616 ±    51,729  ns/op
ListPerformanceBenchmark.linkedListAddition                100  avgt   10      556,255 ±     1,492  ns/op
ListPerformanceBenchmark.linkedListAddition               1000  avgt   10     4087,418 ±    70,355  ns/op
ListPerformanceBenchmark.linkedListAddition              10000  avgt   10    38803,671 ±   183,184  ns/op
ListPerformanceBenchmark.linkedListIteration               100  avgt   10      132,943 ±    11,691  ns/op
ListPerformanceBenchmark.linkedListIteration              1000  avgt   10     1446,802 ±    71,736  ns/op
ListPerformanceBenchmark.linkedListIteration             10000  avgt   10    15400,659 ±   248,582  ns/op
ListPerformanceBenchmark.linkedListRandomAccess            100  avgt   10    10542,868 ±    54,699  ns/op
ListPerformanceBenchmark.linkedListRandomAccess           1000  avgt   10   282911,321 ±    53,185  ns/op
ListPerformanceBenchmark.linkedListRandomAccess          10000  avgt   10  3804708,376 ± 12019,557  ns/op
```

**Benchmark de Memória - Simulação de Banco de Dados:**
```
Benchmark                                                           (databaseResultSize)  Mode  Cnt      Score      Error  Units
ArrayListMemoryBenchmark.simulateDatabaseWithCapacity                                 50  avgt   10    410,677 ±    8,188  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithCapacity                                200  avgt   10   1811,572 ±   17,026  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithCapacity                               1000  avgt   10  10020,254 ±  400,159  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithCapacity                               5000  avgt   10  54318,392 ±  697,086  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithOverestimatedCapacity                    50  avgt   10    443,300 ±   22,627  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithOverestimatedCapacity                   200  avgt   10   2045,477 ±   81,549  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithOverestimatedCapacity                  1000  avgt   10  10330,152 ±  354,787  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithOverestimatedCapacity                  5000  avgt   10  55820,933 ± 1147,980  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithoutCapacity                              50  avgt   10    530,034 ±    8,638  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithoutCapacity                             200  avgt   10   2188,206 ±   37,020  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithoutCapacity                            1000  avgt   10  11407,189 ±   56,066  ns/op
ArrayListMemoryBenchmark.simulateDatabaseWithoutCapacity                            5000  avgt   10  58952,006 ± 3185,085  ns/op
```

**Análise dos Resultados:**

**Adição:**
- **Vencedor: ArrayList com capacidade** - Até 24% mais rápido que sem capacidade
- **ArrayList padrão**: Sofre realocações, especialmente visível em datasets maiores
- **LinkedList**: 3-4x mais lento que ArrayList para adição sequencial

**Acesso Aleatório:**
- **Vencedor absoluto: ArrayList** - Performance constante O(1)
- **LinkedList**: 290x mais lento (1000 elementos), 1040x mais lento (10000 elementos)

**Iteração:**
- **Vencedor: ArrayList** - 4-5x mais rápido que LinkedList
- Cache locality do ArrayList supera LinkedList em todos os cenários

**Simulação Banco de Dados:**
- **Vencedor: ArrayList com capacidade exata** - Melhor performance
- **Capacidade superestimada**: ~3-8% mais lenta (desperdício de memória)
- **Sem capacidade**: 8-29% mais lenta devido às realocações

### 3. BoxingUnboxingBenchmark
**Cenário**: Manipulação de tipos primitivos vs wrapper classes

**Comparações**:
- Soma com boxing automático vs primitivos
- Criação de listas com autoboxing vs boxing explícito
- Comparação de Integer vs int
- Cache de Integer (-128 a 127)

**Como Funciona na JVM**:

- **Tipos primitivos**: Armazenados diretamente na stack ou em arrays contíguos no heap. Operações aritméticas são nativas do processador.

- **Wrapper classes**: São objetos completos no heap com overhead de:
  - Header do objeto (8-16 bytes)
  - Referência ao objeto (4-8 bytes)
  - Campo interno com o valor primitivo

- **Boxing/Unboxing**: 
  - Boxing: `Integer.valueOf(int)` cria objeto no heap
  - Unboxing: `integer.intValue()` extrai valor do objeto
  - Autoboxing faz isso automaticamente, mas com custo

- **Integer Cache**: JVM mantém cache de Integer de -128 a 127. Valores nessa faixa reutilizam mesma instância, por isso `==` funciona. Fora dessa faixa, cada `Integer.valueOf()` cria nova instância.

- **Garbage Collection**: Objetos wrapper criam pressão no GC, enquanto primitivos não geram lixo.

**Resultados dos Benchmarks:**
```
Benchmark                                             (iterations)  Mode  Cnt      Score    Error  Units
BoxingUnboxingBenchmark.createArrayPrimitive                 10000  avgt   10    169,716 ±  2,263  ns/op
BoxingUnboxingBenchmark.createListWithAutoboxing             10000  avgt   10   2095,467 ±  5,625  ns/op
BoxingUnboxingBenchmark.createListWithExplicitBoxing         10000  avgt   10   2099,930 ±  5,011  ns/op
BoxingUnboxingBenchmark.integerComparison                    10000  avgt   10      1,192 ±  0,005  ns/op
BoxingUnboxingBenchmark.integerComparisonHighValue           10000  avgt   10      1,194 ±  0,001  ns/op
BoxingUnboxingBenchmark.primitiveComparison                  10000  avgt   10      1,208 ±  0,034  ns/op
BoxingUnboxingBenchmark.sumWithBoxing                        10000  avgt   10  14957,368 ± 12,896  ns/op
BoxingUnboxingBenchmark.sumWithoutBoxing                     10000  avgt   10   2321,690 ±  4,895  ns/op
```

**Análise dos Resultados:**
- **Vencedor absoluto: Tipos primitivos** em todos os cenários
- **Criação de arrays**: Primitivos são ~12x mais rápidos que listas com boxing
- **Soma com boxing**: ~6.4x mais lenta que soma com primitivos (14.957ns vs 2.321ns)
- **Comparação**: Performance similar entre primitivos e Integer (cache eficiente)
- **Boxing explícito vs automático**: Diferença insignificante (~0.2%)

### 4. LoopVsStreamBenchmark
**Cenário**: Processamento de coleções

**Comparações**:
- Soma: loop tradicional vs enhanced loop vs stream vs parallel stream
- Filtragem: loop vs stream vs parallel stream
- Mapeamento: loop vs stream vs parallel stream

**Como Funciona na JVM**:

- **Loop tradicional**: JIT compiler otimiza loops simples agressivamente:
  - Loop unrolling (desenrolar loops)
  - Eliminação de bounds checking quando possível
  - Vetorização (SIMD) para operações simples

- **Enhanced loop**: Compilado para iterator ou acesso direto ao array. Para ArrayList, vira loop tradicional após otimização JIT.

- **Streams**: 
  - Criam pipeline de operações intermediárias (lazy)
  - Operação terminal executa todo o pipeline
  - Overhead de criação de objetos (lambdas, spliterators)
  - Megamorphic dispatch quando tipos não são monomorphic

- **Parallel Streams**:
  - Usam ForkJoinPool para dividir trabalho entre threads
  - Overhead de thread management e sincronização
  - Eficientes apenas quando trabalho > overhead (geralmente >10k elementos)
  - Spliterator divide dados em chunks para processamento paralelo

**Resultados dos Benchmarks:**
```
Benchmark                                    (size)  Mode  Cnt       Score        Error  Units
LoopVsStreamBenchmark.filterParallelStream     1000  avgt   10   21614,445 ±    230,863  ns/op
LoopVsStreamBenchmark.filterParallelStream    10000  avgt   10   31135,770 ±    119,689  ns/op
LoopVsStreamBenchmark.filterParallelStream   100000  avgt   10   97263,258 ±  14502,865  ns/op
LoopVsStreamBenchmark.filterStream             1000  avgt   10    1648,834 ±     41,512  ns/op
LoopVsStreamBenchmark.filterStream            10000  avgt   10   15277,811 ±    522,790  ns/op
LoopVsStreamBenchmark.filterStream           100000  avgt   10  255483,658 ±   7051,510  ns/op
LoopVsStreamBenchmark.filterTraditionalLoop    1000  avgt   10    1556,107 ±     11,794  ns/op
LoopVsStreamBenchmark.filterTraditionalLoop   10000  avgt   10   14947,726 ±    271,356  ns/op
LoopVsStreamBenchmark.filterTraditionalLoop  100000  avgt   10  164072,332 ±   1520,433  ns/op
LoopVsStreamBenchmark.mapParallelStream        1000  avgt   10   20945,636 ±    407,609  ns/op
LoopVsStreamBenchmark.mapParallelStream       10000  avgt   10   35215,434 ±    216,828  ns/op
LoopVsStreamBenchmark.mapParallelStream      100000  avgt   10  188904,917 ±   1641,266  ns/op
LoopVsStreamBenchmark.mapStream                1000  avgt   10    3222,254 ±     18,280  ns/op
LoopVsStreamBenchmark.mapStream               10000  avgt   10   33516,415 ±    185,165  ns/op
LoopVsStreamBenchmark.mapStream              100000  avgt   10  315635,427 ±   1740,213  ns/op
LoopVsStreamBenchmark.mapTraditionalLoop       1000  avgt   10    2628,149 ±     28,573  ns/op
LoopVsStreamBenchmark.mapTraditionalLoop      10000  avgt   10   31337,441 ±    532,520  ns/op
LoopVsStreamBenchmark.mapTraditionalLoop     100000  avgt   10  294207,133 ±   5125,237  ns/op
LoopVsStreamBenchmark.sumEnhancedLoop          1000  avgt   10     275,576 ±      0,644  ns/op
LoopVsStreamBenchmark.sumEnhancedLoop         10000  avgt   10    3321,109 ±     25,596  ns/op
LoopVsStreamBenchmark.sumEnhancedLoop        100000  avgt   10   30092,801 ±    160,864  ns/op
LoopVsStreamBenchmark.sumParallelStream        1000  avgt   10   16419,363 ±    121,622  ns/op
LoopVsStreamBenchmark.sumParallelStream       10000  avgt   10   27933,112 ±    105,250  ns/op
LoopVsStreamBenchmark.sumParallelStream      100000  avgt   10  102574,688 ±    367,953  ns/op
LoopVsStreamBenchmark.sumStream                1000  avgt   10    2613,264 ±     11,193  ns/op
LoopVsStreamBenchmark.sumStream               10000  avgt   10   26229,401 ±    146,325  ns/op
LoopVsStreamBenchmark.sumStream              100000  avgt   10  230657,614 ± 102571,149  ns/op
LoopVsStreamBenchmark.sumTraditionalLoop       1000  avgt   10     271,621 ±      2,680  ns/op
LoopVsStreamBenchmark.sumTraditionalLoop      10000  avgt   10    3294,008 ±     20,166  ns/op
LoopVsStreamBenchmark.sumTraditionalLoop     100000  avgt   10   29881,967 ±    322,116  ns/op
```

**Análise dos Resultados:**

**Soma:**
- **Vencedor: Loops tradicionais e enhanced** - Performance equivalente
- **Streams**: 8-9x mais lentos que loops tradicionais
- **Parallel streams**: Overhead significativo, só vantajoso em datasets muito grandes

**Filtragem:**
- **Vencedor: Loops tradicionais** - Consistentemente mais rápidos
- **Streams**: ~6% mais lentos que loops (datasets pequenos), até 56% mais lentos (datasets grandes)
- **Parallel streams**: 13x mais lentos (datasets pequenos), melhoram com datasets grandes

**Mapeamento:**
- **Vencedor: Loops tradicionais** - Melhor performance em todos os cenários
- **Streams**: ~23% mais lentos (datasets pequenos), ~7% mais lentos (datasets grandes)
- **Parallel streams**: 8x mais lentos (datasets pequenos), ~36% mais lentos (datasets grandes)

**Conclusão**: Loops tradicionais vencem na maioria dos casos. Parallel streams só são vantajosos em datasets >100k elementos com operações complexas.

### 5. ArrayOptimizationBenchmark
**Cenário**: Operações com arrays

**Comparações**:
- Acesso a matriz 2D: row-major vs column-major
- Array 1D vs 2D para mesmos dados
- Cache de array.length
- System.arraycopy vs loop manual
- Busca linear vs binária

**Como Funciona na JVM**:

- **Row-major vs Column-major**:
  - Arrays 2D são arrays de arrays: `int[N][M]` = array de N referências para arrays de M ints
  - Row-major (`[i][j]`): acessa elementos consecutivos, aproveitando cache de CPU
  - Column-major (`[j][i]`): pula entre arrays diferentes, causando cache misses
  - Cache line típico é 64 bytes (16 ints), row-major carrega próximos elementos

- **Array 1D vs 2D**:
  - Array 1D: bloco contíguo na memória, acesso direto `array[i*width + j]`
  - Array 2D: indireção extra, primeiro acessa `array[i]`, depois `[j]`
  - Array 1D tem melhor localidade de cache e menos indireções

- **Cache de array.length**:
  - `array.length` é um campo final do objeto array
  - JIT compiler pode otimizar acesso repetido
  - Cachear em variável local garante otimização e melhora legibilidade

- **System.arraycopy**: Implementado nativamente, usa instruções otimizadas do processador (memcpy). Loop manual tem overhead de bounds checking e pode não ser vetorizada pelo JIT.

- **Busca linear vs binária**: Busca linear O(N) tem melhor cache locality para arrays pequenos. Busca binária O(log N) vantajosa para arrays grandes, mas causa mais cache misses por pular posições.

**Resultados dos Benchmarks:**
```
Benchmark                                                      (size)  Mode  Cnt          Score         Error  Units
ArrayOptimizationBenchmark.arrayAllocationAndInitialization      1000  avgt   10        169,551 ±       3,828  ns/op
ArrayOptimizationBenchmark.arrayAllocationAndInitialization     10000  avgt   10        168,441 ±       0,718  ns/op
ArrayOptimizationBenchmark.arrayAllocationWithSystemArraycopy    1000  avgt   10        250,341 ±       3,876  ns/op
ArrayOptimizationBenchmark.arrayAllocationWithSystemArraycopy   10000  avgt   10        242,953 ±       0,717  ns/op
ArrayOptimizationBenchmark.findElementBinarySearch               1000  avgt   10         23,354 ±       0,123  ns/op
ArrayOptimizationBenchmark.findElementBinarySearch              10000  avgt   10         35,032 ±       0,212  ns/op
ArrayOptimizationBenchmark.findElementLinearSearch               1000  avgt   10     135437,461 ±     358,858  ns/op
ArrayOptimizationBenchmark.findElementLinearSearch              10000  avgt   10   13659070,835 ±   48314,124  ns/op
ArrayOptimizationBenchmark.sum1DArray                            1000  avgt   10     233345,740 ±    1055,239  ns/op
ArrayOptimizationBenchmark.sum1DArray                           10000  avgt   10   23480983,623 ±   94849,806  ns/op
ArrayOptimizationBenchmark.sum1DArrayCachedLength                1000  avgt   10     233794,646 ±    1204,659  ns/op
ArrayOptimizationBenchmark.sum1DArrayCachedLength               10000  avgt   10   23505936,435 ±   89084,879  ns/op
ArrayOptimizationBenchmark.sum2DArrayColumnMajor                 1000  avgt   10     614465,390 ±    3561,124  ns/op
ArrayOptimizationBenchmark.sum2DArrayColumnMajor                10000  avgt   10  274009434,400 ± 4072038,135  ns/op
ArrayOptimizationBenchmark.sum2DArrayRowMajor                    1000  avgt   10     234519,267 ±     949,300  ns/op
ArrayOptimizationBenchmark.sum2DArrayRowMajor                   10000  avgt   10   23881219,802 ±   73428,784  ns/op
```

**Análise dos Resultados:**

**Alocação de Arrays:**
- **Vencedor: Inicialização manual** - ~32% mais rápido que System.arraycopy
- System.arraycopy tem overhead adicional para casos simples

**Busca:**
- **Vencedor absoluto: Busca binária** - 5800x mais rápida (1000 elementos), 390000x mais rápida (10000 elementos)
- Busca linear cresce linearmente O(N), binária cresce logaritmicamente O(log N)

**Soma de Arrays 1D:**
- **Performance equivalente**: Cache de length não mostra diferença significativa
- JIT compiler otimiza ambos os casos eficientemente

**Suma de Arrays 2D:**
- **Vencedor: Row-major (acesso por linha)** - Melhor localidade de cache
- **Column-major**: 2.6x mais lento (1000 elementos), 11.5x mais lento (10000 elementos)
- Cache misses destroem performance do column-major

**Conclusão**: Localidade de cache é crucial. Row-major aproveita cache lines, busca binária domina para arrays grandes.

## Resultados Esperados

### String Concatenation (10/100/1000 iterações)
- **Concatenação simples**: ~1000x mais lenta que StringBuilder (para 1000 iterações)
- **StringBuilder**: Performance consistente
- **StringBuilder com capacidade**: ~20% mais rápido que StringBuilder padrão

### List Performance (100/1000/10000 elementos)
- **ArrayList acesso aleatório**: ~100x mais rápido que LinkedList
- **LinkedList inserção**: Vantagem marginal apenas para inserções no início/meio
- **ArrayList com capacidade**: ~30% mais rápido para inserções sequenciais

### Boxing/Unboxing
- **Primitivos vs Wrapper**: ~3-5x mais rápidos
- **Cache de Integer**: Comparação == funciona apenas para -128 a 127
- **Autoboxing**: Overhead significativo em loops

### Loop vs Stream
- **Operações simples**: Loops ~2-3x mais rápidos
- **Operações complexas**: Streams mais legíveis, performance similar
- **Parallel streams**: Vantagem com datasets >10000 elementos

### Array Optimizations
- **Row-major vs Column-major**: ~2-3x diferença devido ao cache
- **1D vs 2D arrays**: Arrays 1D ~20% mais rápidos
- **Busca binária**: ~log(n) vs n para busca linear

## Dicas de Otimização

1. **Strings**: Use StringBuilder para múltiplas concatenações
2. **Coleções**: ArrayList para acesso aleatório, LinkedList para inserções frequentes
3. **Tipos**: Prefira primitivos sobre wrapper classes
4. **Loops**: Use loops simples para operações básicas, Streams para legibilidade
5. **Arrays**: Acesse em ordem sequencial (row-major), cache o length
6. **Capacidade**: Defina capacidade inicial quando conhecer o tamanho

## Glossário de Termos Técnicos

### Complexidade Algorítmica
- **O(1)**: Tempo constante - operação executa sempre no mesmo tempo, independente do tamanho dos dados
- **O(N)**: Tempo linear - tempo cresce proporcionalmente ao tamanho dos dados (2x dados = 2x tempo)
- **O(N²)**: Tempo quadrático - tempo cresce exponencialmente (2x dados = 4x tempo)
- **O(log N)**: Tempo logarítmico - tempo cresce muito lentamente (1000x dados = ~10x tempo)

### Performance e Otimização
- **Overhead**: Custo adicional de processamento ou memória necessário para uma operação (ex: boxing cria overhead de criação de objetos)
- **Cache hit/miss**: Hit = dados estão no cache (rápido), Miss = dados não estão no cache (lento)
- **Cache locality**: Quando dados relacionados estão próximos na memória, aproveitando melhor o cache da CPU
- **Cache line**: Bloco de dados (tipicamente 64 bytes) que a CPU carrega do cache de uma vez
- **Warmup**: Período inicial onde JVM aquece código (compilação JIT) antes das medições reais
- **JIT Compiler**: Compilador Just-In-Time que otimiza código Java em tempo de execução

### Acesso a Memória
- **Row-major**: Acessar matriz por linha (consecutivo na memória): `[0][0], [0][1], [0][2]...`
- **Column-major**: Acessar matriz por coluna (saltando na memória): `[0][0], [1][0], [2][0]...`
- **Contiguous memory**: Dados armazenados em posições consecutivas na memória (melhor para cache)
- **Memory fragmentation**: Memória dividida em pequenos blocos não-consecutivos (pior para performance)

### Boxing e Tipos
- **Boxing**: Converter tipo primitivo (`int`) para objeto wrapper (`Integer`)
- **Unboxing**: Converter objeto wrapper (`Integer`) para tipo primitivo (`int`)
- **Autoboxing**: Boxing/unboxing automático feito pelo compilador Java
- **Wrapper classes**: Classes que encapsulam tipos primitivos (Integer, Double, Boolean, etc.)

### Estruturas de Dados
- **Array realocation**: Quando array precisa ser redimensionado, criando novo array maior e copiando dados
- **Capacity**: Tamanho interno alocado (pode ser maior que o número de elementos)
- **Load factor**: Razão entre elementos utilizados e capacidade total
- **Indirection**: Nível extra de acesso - array 2D precisa acessar array[i] primeiro, depois [j]

### Paralelização
- **Thread overhead**: Custo de criar, gerenciar e sincronizar threads
- **Fork/Join**: Modelo onde tarefas são divididas recursivamente entre threads
- **Spliterator**: Objeto que divide coleções em partes para processamento paralelo
- **Thread contention**: Competição entre threads pelo mesmo recurso (causa lentidão)

### JVM e Compilação
- **Megamorphic dispatch**: Quando JVM não consegue otimizar chamadas de método devido a muitos tipos diferentes
- **Loop unrolling**: Otimização onde loop é "desenrolado" para reduzir overhead de controle
- **Bounds checking**: Verificação se índice está dentro dos limites do array
- **Vectorization (SIMD)**: Execução de mesma operação em múltiplos dados simultaneamente

### Medições e Estatística
- **Mode avgt**: Modo de benchmark que mede tempo médio por operação
- **Error margin (±)**: Margem de erro estatística das medições
- **ns/op**: Nanossegundos por operação (1 nanossegundo = 0.000000001 segundo)
- **Throughput**: Número de operações por unidade de tempo

### Garbage Collection
- **GC pressure**: Pressão no Garbage Collector devido à criação excessiva de objetos temporários
- **Memory leak**: Objetos que não são coletados pelo GC, causando uso crescente de memória
- **Object lifecycle**: Tempo de vida de um objeto desde criação até coleta pelo GC

## Ambiente de Teste

- **Java**: 8+
- **JMH**: 1.36
- **Maven**: 3.6+

Os benchmarks são configurados com:
- 5 iterações de warmup (1s cada)
- 10 iterações de medição (1s cada)
- 1 fork
- Modo: Tempo médio por operação