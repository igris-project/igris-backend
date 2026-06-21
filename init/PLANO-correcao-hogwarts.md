# Plano de Correção — Seed Hogwarts (4-seed-hogwarts.sql)

Análise feita apenas sobre a instituição **Hogwarts (id 1000)**, cruzando `turma`, `matriz`, `disponibilidade`, `usuario_disciplina`, `coordenacao_vinculo` e `coordenador_curso_instituicao`.

## 1. Diagnóstico (números reais do seed atual)

### 1.1 Déficit estrutural de disponibilidade (causa principal dos conflitos)

| Semestre/Turno | Demanda (aulas/semana) | Oferta (prof-slots) | Déficit |
|---|---|---|---|
| 2026.1 — Matutino | 450 | 200 | **-250** |
| 2026.1 — Vespertino | 450 | 200 | **-250** |
| 2026.1 — Noturno | 450 | 200 | **-250** |
| 2026.2 — (idem, os 3 turnos) | 450 cada | 200 cada | **-250 cada** |

A demanda é **2,25× a oferta**: 480 turmas × ~5,6 disciplinas = 2.700 aulas/ano, mas os 120 professores têm só **5 slots cada por semestre** (600 slots/semestre vs 1.350 necessários). É matematicamente impossível gerar grade sem conflito — nenhum ajuste no algoritmo resolve isso.

### 1.2 Turmas com mais disciplinas do que dias disponíveis

**432 turmas têm 6 disciplinas**, mas a disponibilidade só cobre **segunda a sexta (5 dias)** — não existe nenhum registro para sábado. Uma turma só assiste 1 aula por dia no seu turno, logo 6 disciplinas em 5 dias = conflito garantido em 90% das turmas.

### 1.3 Concentração extrema de disciplinas em 1 professor

1.333 dos 2.700 pares (turma, disciplina) têm **apenas 1 professor possível**, e 18 disciplinas têm demanda maior que a capacidade total do único professor habilitado:

| Disciplina | Demanda (turmas) | Profs habilitados | Capacidade (slots/ano) |
|---|---|---|---|
| Itinerário Extensionista I | 195 | 1 | 10 |
| Itinerário Extensionista III | 181 | 1 | 10 |
| Fisiologia Humana | 32 | 1 | 10 |
| Teoria Geral da Administração | 31 | 1 | 10 |
| Programação Web | 24 | 1 | 10 |
| Patologia Humana | 22 | 1 | 10 |
| + 12 outras | 11–19 | 1 | 10 |

### 1.4 Professores fora da coordenação do curso

Em **1.514 dos 2.700 pares**, nenhum professor habilitado na disciplina está vinculado (via `coordenacao_vinculo`) a uma coordenação que atende o curso da turma (`coordenador_curso_instituicao`). Se o gerador filtra professor por coordenação, mais da metade da matriz já nasce sem candidato válido.

### 1.5 Disponibilidade fragmentada

Os 5 slots de cada professor estão espalhados pelos 3 turnos (todos os 240 prof-semestres tocam 3 turnos). Slots isolados em turnos diferentes no mesmo dia ainda ativam a penalidade `peso_conflito_aula_mesmo_dia_turnos_distintos`.

## 2. Metas

- Oferta ≥ 1,3× demanda por (semestre, turno) — folga mínima para o algoritmo otimizar.
- Toda disciplina da matriz com ≥ 3 professores habilitados.
- Capacidade do conjunto de professores de cada disciplina ≥ demanda da disciplina.
- Nenhuma turma com mais disciplinas que dias letivos disponíveis no seu turno.
- Todo par (turma, disciplina) com ≥ 1 professor habilitado, disponível no turno/semestre **e** vinculado à coordenação do curso.

## 3. Plano de implementação

### Fase 1 — Reduzir demanda por turma (resolve 1.2)
Limitar a matriz a **5 disciplinas por turma** (= dias seg–sex). Alternativa: manter 6 e adicionar disponibilidade no sábado (dia 7), mas reduzir para 5 é mais simples e realista.
- Efeito: demanda cai de 2.700 → ~2.268 aulas/ano (~378 por semestre/turno).

### Fase 2 — Ampliar e concentrar disponibilidade (resolve 1.1 e 1.5)
Passar de 5 para **12 slots por professor por semestre**, concentrados em **2 turnos fixos por professor** (5 dias × 2 turnos = 10) + 2 slots extras no turno principal, ou simplesmente **5 dias × 2 turnos = 10 slots** com 60 professores por par de turnos.
- Distribuição alvo por turno: 120 profs × ~4 dias/turno ≈ **480–500 slots por (semestre, turno)** vs demanda de ~378 → folga de ~1,3×.
- Concentrar cada professor em no máximo 2 turnos adjacentes (matutino+vespertino ou vespertino+noturno) para reduzir a penalidade de turnos distintos no mesmo dia.

### Fase 3 — Redistribuir usuario_disciplina (resolve 1.3)
Regerar a tabela garantindo: cada disciplina presente na matriz com **3–5 professores**; carga prevista por professor ≤ ~10 aulas/semestre (demanda 1.134/semestre ÷ 120 profs ≈ 9,5). As disciplinas transversais (Itinerários Extensionistas, LIBRAS, TGA) devem ter 10+ professores cada, pois aparecem em dezenas de turmas.

### Fase 4 — Alinhar coordenações (resolve 1.4)
Para cada curso com turmas, garantir que os professores habilitados nas suas disciplinas tenham `coordenacao_vinculo` com a coordenação que atende o curso. Como Hogwarts tem só 4 coordenações para 40 cursos, o mais simples é: distribuir os 40 cursos entre as 4 casas e vincular cada professor às casas dos cursos cujas disciplinas ele leciona (hoje há 144 vínculos; serão ~300–400).

### Fase 5 — Regeneração do seed
Reescrever as seções `usuario_disciplina`, `matriz`, `disponibilidade` e `coordenacao_vinculo` do `4-seed-hogwarts.sql` via script (gerador determinístico, seed fixo), mantendo IDs ≥ 1000 e `ON CONFLICT DO NOTHING`.

### Fase 6 — Validação automática
Script de verificação (SQL ou Python) que roda após o seed e confirma:

```sql
-- exemplo: demanda vs oferta por semestre/turno
SELECT t.semestre, t.id_turno,
       COUNT(m.id_matriz) AS demanda,
       (SELECT COUNT(*) FROM disponibilidade d
         WHERE d.id_instituicao = 1000
           AND d.semestre = t.semestre AND d.id_turno = t.id_turno) AS oferta
FROM turma t JOIN matriz m USING (id_turma)
WHERE t.id_instituicao = 1000
GROUP BY 1, 2;
```

Checagens: oferta/demanda ≥ 1,3 em todo (semestre, turno); nenhuma disciplina da matriz com < 3 profs; nenhum par (turma, disciplina) sem professor válido (turno + semestre + coordenação); nenhuma turma com mais disciplinas que dias disponíveis.

## 3.1 Modo "realista-difícil" com tensões por gene (aplicado por solicitação)

Para que o seed represente a dificuldade real do problema de timetabling, a versão final NÃO é 100% alocável de propósito: **~89,4% das 2.268 aulas são alocáveis** (83,6%–93,7% conforme semestre/turno, medido por matching máximo), com oferta entre 0,98 e 1,02× a demanda por turno. Os ~10% restantes são conflitos reais que o algoritmo deve detectar e penalizar.

Além da escassez, cada perfil de professor ativa um **peso/gene diferente** do algoritmo — assim, configurações distintas dos pesos produzem grades visivelmente diferentes:

| Tensão no seed | Gene/penalidade ativada | Qtd profs |
|---|---|---|
| 8 profs disponíveis manhã+noite (turnos 1 e 3) | `peso_conflito_aula_mesmo_dia_turnos_distintos` | 8 |
| 24 profs só com dias consecutivos (seg-ter, qua-qui...) | `peso_conflito_dia_seguinte` | 24 |
| 8 profs "raros" (1 dia/semana) recebendo disciplinas de demanda média | `peso_conflito_sobrecarga_professor` | 8 |
| 8 profs disponíveis apenas seg/ter | `peso_conflito_semana_desbalanceada` | 8 |

Há ainda 18 profs de um único turno, 26 de dois turnos, 36 integrais e ~44 disciplinas com 1 único professor habilitado (gargalos de alocação).

## 4. Ordem de execução sugerida

1. Fase 1 (corte da matriz) — rápido, já elimina os 432 casos impossíveis.
2. Fases 2+3 juntas (são interdependentes: slots × habilitação).
3. Fase 4 (coordenações).
4. Fases 5+6 (gerar novo seed + validar).
