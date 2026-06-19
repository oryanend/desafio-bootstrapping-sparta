<h1 align="center">Desafio Técnico da SPARTA</h1>
<div align="center">
  <img src="https://www.sparta.com.br/wp-content/uploads/LOGO_SPARTA_RGB__COLORIDO-2.png" alt="Sparta Fundos de Investimento Logo" style="height: 8rem;">
</div>
<p align='center'>
    <img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white"/>
    <img src="https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white"/>
    <img src="https://img.shields.io/badge/Apache%20Maven-C71A36?style=for-the-badge&logo=Apache%20Maven&logoColor=white"/>
    <img src="https://img.shields.io/badge/GitHub%20Actions-2088FF?style=for-the-badge&logo=github-actions&logoColor=white"/>
</p>


## 🔍 Visão Geral

### O Desafio

Dado um conjunto de títulos pré-fixados do Tesouro Nacional (LTN e NTN-F) com seus preços de mercado, construir a curva zero-cupom: para cada vértice de pagamento, retornar prazo em dias úteis, fator de desconto $d_i$ e taxa spot anual $s_i$ na base 252. O processo é o **bootstrapping**.

### O que foi entregue

- **R1** – Montagem da matriz de fluxos $C \in \mathbb{R}^{m \times n}$ e vetor de preços $P$ a partir dos dados ANBIMA.
- **R2** – Resolução de $Cd = P$ pelo método de substituição progressiva.
- **R3** – Conversão $d_i \to s_i = d_i^{-252/DU_i} - 1$.
- **R4** – Contagem de dias úteis, excluindo fins de semana e feriados ANBIMA.
- **R5** – Re-precificação de cada título com a curva gerada; erro abaixo de $10^{-4}$ obrigatório.
- CI/CD com GitHub Actions: pipelines de linting e testes automatizados.

## Índice
- 🔍 [Visão Geral](#-visão-geral)
- 📐 [Modelagem do Problema](#-a-modelagem-do-problema)
- ⚡ [Método de Resolução](#-b-método-de-resolução)
- 📊 [Complexidade](#-c-complexidade)
- 📄 [Pré-requisitos](#-pré-requisitos)
- 🔧 [Como executar](#-como-executar)
- 💻 [Tecnologias](#-tecnologias)
- 👥 [Autor](#-autor)


## 📐 (a) Modelagem do Problema

O preço de qualquer título é a soma dos fluxos futuros descontados:

$$P = \sum_{i=1}^{n} VF_i \cdot d_i$$

Com $m$ títulos e $n$ datas de pagamento distintas, o conjunto de equações forma o sistema linear:

$$C \cdot d = P$$

onde $C_{ji}$ é o valor futuro que o título $j$ paga na data $T_i$ (zero quando não há pagamento naquela data).

Ordenando os títulos por vencimento e selecionando um por data de vencimento, cada novo título introduz exatamente um vértice novo. $C$ torna-se triangular inferior:

```
[ C₁₁   0    0  ]   [ LTN jul/26   → único fluxo em T₁                         ]
[  0   C₂₂   0  ] = [ LTN out/26   → único fluxo em T₂                         ]
[ C₃₁   0   C₃₃ ]   [ NTN-F jan/27 → cupom em T₁ (já resolvido), principal em T₃ ]
```

LTNs são zero-cupom: uma linha, uma incógnita. NTN-Fs pagam cupons em vértices anteriores (já calculados) e adicionam apenas o principal como incógnita nova.


## ⚡ (b) Método de Resolução

**Substituição progressiva (forward substitution)**, linha a linha:

$$d_1 = \frac{P_1}{C_{11}}$$

$$d_k = \frac{P_k - \sum_{i=1}^{k-1} C_{ki} \cdot d_i}{C_{kk}}, \quad k = 2, \dots, n$$

Eliminação gaussiana (LU) produz uma triangular como resultado final. Aqui $C$ já nasce triangular pela seleção e ordenação dos títulos. Usar LU introduziria $O(n^3)$ operações de pivoteamento sem nenhum ganho.


## 📊 (c) Complexidade

| Etapa | Complexidade |
|---|---|
| Montagem de C e P | $O(m \cdot n)$ |
| Verificação triangular | $O(n^2)$ |
| Substituição progressiva | $O(n^2)$ |
| Validação R5 (re-precificação) | $O(m \cdot n)$ |
| **Total** | **$O(n^2)$** |

$m$ = títulos selecionados; $n$ = vértices únicos. O sistema é quadrado ($m = n$), então $O(m \cdot n) = O(n^2)$.


## 📄 Pré-requisitos

| Tecnologia | Versão | Download |
|---|---|---|
| Java (JDK) | 17+ | https://adoptium.net |
| Maven | 3.6+ | https://maven.apache.org/download.cgi |

> O projeto inclui o Maven Wrapper (`./mvnw`). Não é necessário instalar o Maven separadamente.


## 🔧 Como executar

### 1. Clone o repositório

```bash
git clone git@github.com:oryanend/desafio-bootstrapping-sparta.git
```

### 2. Execute os testes

```bash
./mvnw test
```

O teste de R5 valida, com os dados reais do desafio (data-base 2026-06-01, 2 LTNs + 1 NTN-F), que o erro de re-precificação fica abaixo de $10^{-4}$.

### 3. Execute a aplicação

```bash
./mvnw spring-boot:run
```


## 💻 Tecnologias

<p>
  <img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white"/>
  <img src="https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/Apache%20Maven-C71A36?style=for-the-badge&logo=Apache%20Maven&logoColor=white"/>
  <img src="https://img.shields.io/badge/GitHub%20Actions-2088FF?style=for-the-badge&logo=github-actions&logoColor=white"/>
  <img src="https://img.shields.io/badge/commitlint-white?style=for-the-badge&logo=commitlint&logoColor=3c3c43"/>
  <img src="https://img.shields.io/badge/IntelliJIDEA-000000.svg?style=for-the-badge&logo=intellij-idea&logoColor=white"/>
</p>


## 👥 Autor

| [<img src="https://avatars.githubusercontent.com/u/135620793?v=4" width=115><br><sub>Ryan Oliveira</sub>](https://github.com/oryanend) |
| :---: |
