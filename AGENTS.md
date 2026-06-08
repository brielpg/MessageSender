# AGENTS.md - Instruções para Agentes de Código

Este arquivo define as regras e convenções que devem ser seguidas por qualquer agente de IA (ou desenvolvedor) ao modificar este projeto.

---

## Regras Obrigatórias

---

### 1. Sincronia Código-Documentação
- Toda alteração no código **deve** ter sua documentação correspondente atualizada (README, ARCHITECTURE, javadoc quando aplicável)
- Toda alteração na documentação **deve** refletir exatamente o estado atual do código
- Se um requisito mudar, atualize **ambos** no mesmo commit/pull request
- Informação desatualizada em qualquer lado é considerada **dívida técnica** e deve ser corrigida imediatamente

---

### 2. Princípios de Código

#### SOLID
| Princípio                 | Como aplicar                                                                                                                 |
|---------------------------|------------------------------------------------------------------------------------------------------------------------------|
| **S**ingle Responsibility | Cada classe deve ter uma única responsabilidade e um único motivo para mudar                                                 |
| **O**pen/Closed           | Classes abertas para extensão, fechadas para modificação (ex: novos providers via interface, sem alterar código existente)   |
| **L**iskov Substitution   | Subtipos devem ser substituíveis por seus tipos base sem quebrar o sistema                                                   |
| **I**nterface Segregation | Interfaces coesas e específicas; não criar interfaces genéricas que forçam implementações a depender de métodos que não usam |
| **D**ependency Inversion  | Depender de abstrações, não de implementações concretas; injetar dependências                                                |

#### Object Calisthenics
1. **Um nível de indentação por método** - não aninhar IFs, usar early return/extração
2. **Não usar ELSE** - preferir early return, polimorfismo ou strategy
3. **Wrap todas as primitivas** - `Email`, `PhoneNumber`, `MessageBody` como objetos de valor
4. **Coleções como primeiro-cidadão** - criar classes específicas para coleções com comportamento
5. **Um ponto por linha** - não encadear chamadas além do necessário (Lei de Demeter)
6. **Não abrevie nomes** - nomes completos e expressivos
7. **Mantenha classes pequenas** - < 200 linhas, de preferência < 100
8. **Mantenha métodos pequenos** - < 15 linhas, de preferência < 10
9. **Sem getters/setters públicos** - Tell, don't ask; encapsular comportamento

#### Clean Code
- Nomes revelam intenção: `emailSender` e não `env`, `messageOrchestrator` e não `mgr`
- Funções fazem uma coisa só e são pequenas
- Comentários só quando estritamente necessário - o código deve se auto-documentar
- Testes são obrigatórios para lógica de negócio
- Trate exceções adequadamente, não as engula

---

### 3. Convenções de Código

#### Java
- Seguir convenções padrão Oracle (camelCase, PascalCase, CONSTANT_CASE)
- Usar `record` para DTOs imutáveis (Java 14+)
- Usar `Optional` para retornos que podem ser vazios, nunca para parâmetros ou campos
- Injeção de dependência via construtor (não `@Autowired` em campo)

#### Testes
- Nome do teste deve descrever o cenário e resultado esperado
- Padrão: `should_[expected]_when_[condition]`
- Cobertura mínima: serviços e providers

---

### 4. Fluxo de Trabalho
1. Leia a documentação existente (README, ARCHITECTURE, AGENTS)
2. Entenda o requisito antes de codificar
3. Implemente seguindo os princípios acima
4. Atualize a documentação se necessário
5. Verifique se código e docs estão consistentes
