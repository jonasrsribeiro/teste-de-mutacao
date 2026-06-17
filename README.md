# carrinho-mutacao — Demonstração de Teste de Mutação com PIT

Projeto Maven em Java 17 que demonstra o conceito de **Teste de Mutação** usando o framework [PIT (Pitest)](https://pitest.org/).

---

## 1. Compilar e rodar os testes

```bash
mvn test
```

Todos os 14 testes devem passar (BUILD SUCCESS).

---

## 2. Executar o Pitest (análise de mutação)

```bash
mvn org.pitest:pitest-maven:mutationCoverage
```

O processo pode levar 1-3 minutos, pois o PIT compila, injeta cada mutante e executa a suite de testes para cada um.

---

## 3. Onde fica o relatório

Após a execução, o relatório HTML é gerado em:

```
target/pit-reports/index.html
```

Abra esse arquivo no navegador. Ele mostra, por classe:

- Quantos mutantes foram gerados
- Quantos foram **mortos** (testes detectaram a mutação)
- Quantos **sobreviveram** (testes não detectaram — lacunas na suite)
- O **score de mutação** (% mortos / total)

---

## 4. Mutantes planejados

A tabela abaixo descreve 5 mutantes representativos gerados pelo PIT, seus operadores e status esperado com a suite inicial:

| # | Operador | Classe | Código Original | Mutante Gerado | Status Esperado |
|---|----------|--------|-----------------|----------------|-----------------|
| 1 | **ROR** — Relational Operator Replacement | `Carrinho` | `total > 200` | `total >= 200` | **Sobrevive** — os testes usam 250.0, não o valor exato 200; `> 200` e `>= 200` produzem o mesmo resultado para 250 |
| 2 | **ROR** — Relational Operator Replacement | `Carrinho` | `total > 100` | `total >= 100` | **Sobrevive** — os testes usam 150.0; o resultado é o mesmo para `> 100` e `>= 100` com esse valor |
| 3 | **AOR** — Arithmetic Operator Replacement | `CalculadoraDesconto` | `item.getSubtotal() * 0.1` | `item.getSubtotal() / 0.1` | **Morto** — `comDescontoParaQuantidadeAcimaDe10` espera 11.0; o mutante retornaria 1100.0 |
| 4 | **COR** — Conditional Operator Replacement | `Carrinho` | `total == 0 \|\| !ativo` | `total == 0 && !ativo` | **Morto** — `freteCarrinhoInativo` tem total=50 e ativo=false; com `&&`, a condição é falsa e o frete não seria 0 |
| 5 | **IOD** — Invocation/Operation Deletion (VOID_METHOD_CALLS) | `Carrinho` | `itens.add(item)` | *(chamada removida)* | **Morto** — `totalComMultiplosItens` verificaria total=0 em vez de 130.0 |

> **Observação sobre ROR nos limiares de frete:** esses dois mutantes sobrevivem intencionalmente com a suite inicial para demonstrar que testar apenas "dentro do intervalo" não garante cobertura de fronteira. A seção seguinte mostra como eliminá-los.

---

## 5. Mutantes Equivalentes

### O que são

Um **mutante equivalente** é uma versão do código que, apesar de sintaticamente diferente do original, produz **exatamente o mesmo comportamento observável** em todos os casos possíveis. Esses mutantes **nunca podem ser mortos** por nenhum teste, pois não há como distingui-los do programa original.

### Como identificar

Ao analisar o relatório, um mutante que sobrevive pode ser:

1. **Lacuna real** — o teste não exercita aquele caminho → adicione ou ajuste o teste.
2. **Mutante equivalente** — a mudança não altera o comportamento → deve ser excluído do score.

**Exemplo clássico no projeto:**

```java
// Original:
if (total == 0 || !ativo) { return 0; }

// Mutante equivalente hipotético (reordenação):
if (!ativo || total == 0) { return 0; }
```

A reordenação dos operandos de `||` não muda o resultado (||  é comutativo e ambos os ramos levam ao mesmo `return 0`). Esse mutante é equivalente.

### Como excluir do score

No `pom.xml`, use `<excludedMethods>` para ignorar métodos cujos mutantes são sistematicamente equivalentes:

```xml
<configuration>
    <excludedMethods>
        <param>get*</param>   <!-- getters simples sem lógica -->
    </excludedMethods>
</configuration>
```

Ou anote a linha no código (modo avançado):

```java
@SuppressWarnings("java:S...") // equivalente documentado
```

### Impacto no score

Excluir mutantes equivalentes **aumenta a confiabilidade do score**, pois o denominador passa a refletir apenas mutações realmente distinguíveis. Um score de 80% sem equivalentes é mais significativo que 85% com eles incluídos.

---

## 6. Score de Mutação

### Fórmula

```
Score de Mutação = (Mutantes Mortos / Total de Mutantes) × 100
```

### Tabela de interpretação

| Score | Interpretação |
|-------|--------------|
| < 50% | Cobertura insuficiente — muitas lacunas críticas na suite |
| 50–65% | Razoável — cobre os caminhos principais, mas falha em condicionais e fronteiras |
| 65–80% | Bom — maioria dos defeitos detectada; alguns casos de fronteira descobertos |
| 80–90% | Muito bom — suite robusta, poucos pontos cegos |
| > 90% | Excelente — alta confiança; verificar se não há mutantes equivalentes inflando o score |

### Score esperado neste projeto (suite inicial)

Com os 14 testes fornecidos, o score inicial típico fica em torno de **65–78%**. Os principais mutantes sobreviventes identificados são:

- `total > 200` → `total >= 200` (fronteira não testada)
- `total > 100` → `total >= 100` (fronteira não testada)
- Mutações em `calcularTotalComFrete()` (método não testado diretamente)

### Como melhorar o score

Para matar os mutantes ROR dos limiares, adicione testes com os valores exatos de fronteira:

```java
@Test
void freteTotalExatamente200EhQuinze() {
    Carrinho carrinho = new Carrinho(true);
    carrinho.addItem(new ItemCarrinho(new Produto("X", 200.0, Categoria.ELETRONICO), 1));
    assertEquals(15.0, carrinho.calcularFrete()); // 200 não é > 200, portanto não é grátis
}

@Test
void freteTotalExatamente100EhVinteCinco() {
    Carrinho carrinho = new Carrinho(true);
    carrinho.addItem(new ItemCarrinho(new Produto("X", 100.0, Categoria.VESTUARIO), 1));
    assertEquals(25.0, carrinho.calcularFrete()); // 100 não é > 100, portanto frete normal
}

@Test
void totalComFreteCorreto() {
    Carrinho carrinho = new Carrinho(true);
    carrinho.addItem(new ItemCarrinho(new Produto("X", 50.0, Categoria.VESTUARIO), 1));
    // total=50, frete=25 → totalComFrete=75
    assertEquals(75.0, carrinho.calcularTotalComFrete());
}
```

Com esses três testes adicionais, o score deve subir para **85–95%**.
