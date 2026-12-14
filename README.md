# Finora

**Controle financeiro familiar, simples, organizado e compartilhado.**

O Finora é uma aplicação de gestão financeira desenvolvida para ajudar pessoas e famílias a organizarem suas despesas, acompanharem seus compromissos financeiros e administrarem seus recursos em um único lugar.

A proposta é substituir controles manuais e planilhas por uma plataforma centralizada, intuitiva e acessível, permitindo que os membros de um mesmo núcleo familiar acompanhem e atualizem as informações financeiras em tempo real.

> Projeto em desenvolvimento.

---

## Objetivo

O objetivo do Finora é oferecer uma experiência completa de controle financeiro compartilhado, permitindo que seus usuários tenham maior visibilidade sobre suas despesas, pagamentos e compromissos futuros.

A aplicação busca unir simplicidade de utilização, segurança das informações e flexibilidade para diferentes organizações familiares.

## Funcionalidades

As funcionalidades previstas para o projeto incluem:

### Gestão de núcleos familiares
- Criação e gerenciamento de núcleos financeiros.
- Convite de novos membros.
- Controle de participantes e permissões individuais.
- Compartilhamento de informações financeiras.
- Transferência de propriedade e gerenciamento de membros.

### Gestão de despesas
- Cadastro, edição e acompanhamento de despesas.
- Organização por categorias.
- Controle de vencimentos e pagamentos.
- Identificação de despesas pagas e pendentes.
- Alertas de possíveis despesas duplicadas.
- Histórico de alterações.

### Cartões de crédito
- Cadastro e gerenciamento de cartões.
- Controle de limites.
- Configuração de fechamento e vencimento de faturas.
- Parcelamento de compras.
- Acompanhamento de faturas e parcelas futuras.
- Registro de pagamentos parciais ou integrais.

### Controle financeiro
- Acompanhamento de despesas por período.
- Visualização de compromissos financeiros.
- Organização de informações por núcleo familiar.
- Histórico financeiro e auditoria.

### Segurança e permissões
- Autenticação por e-mail e senha.
- Gerenciamento de sessões.
- Controle de acesso baseado em papéis e permissões.
- Registro de atividades relevantes.
- Proteção dos dados de cada núcleo familiar.

---

## Tecnologias

O projeto utiliza tecnologias modernas para construir uma aplicação escalável, organizada e preparada para diferentes plataformas.

### Backend
- Java
- Spring Boot
- Spring Web
- Spring Data JPA / Hibernate
- Spring Security
- Bean Validation
- MySQL
- Flyway
- Swagger / OpenAPI
- JUnit 5
- Mockito
- Maven

### Frontend
- Angular
- TypeScript
- Ionic
- Capacitor
- SCSS
- Angular Router
- Reactive Forms
- HttpClient
- RxJS

### Infraestrutura e ferramentas
- Git
- GitHub
- Docker
- GitHub Actions

---

## Arquitetura

O Finora será desenvolvido utilizando uma arquitetura de **Monólito Modular**, mantendo os domínios organizados e separados por responsabilidades.

A proposta é evitar complexidade prematura, preservar a independência das regras de negócio e facilitar a evolução da aplicação.

Princípios adotados:

- Separação clara entre apresentação, aplicação, domínio e infraestrutura.
- Regras de negócio centralizadas no backend.
- Independência do domínio em relação a tecnologias de persistência.
- Contratos de API explícitos e documentados.
- Utilização de transações para operações que exigem consistência.
- Precisão decimal para operações financeiras.
- Testes automatizados para regras de negócio e cenários críticos.
- Segurança aplicada em todas as operações protegidas.

O backend disponibilizará uma API compartilhada entre as aplicações Web e Mobile.

---

## Plataformas

O projeto tem como objetivo disponibilizar o Finora em duas plataformas:

- **Web:** aplicação acessível pelo navegador.
- **Mobile:** aplicação para dispositivos móveis, utilizando Ionic e Capacitor.

Ambas utilizarão o mesmo backend e compartilharão as regras de negócio.

---

## Desenvolvimento

### Arquivos só no seu computador (não vão para o GitHub)

Estes caminhos existem no workspace para uso no chat (`@docs/...`, `@finora.env.example`) e para agentes, mas estão no `.gitignore` e **nunca** entram no remoto:

| Caminho | Uso |
|---|---|
| `docs/` | backlog, QA, review, documentação técnica |
| `scripts/` | automações locais (ex.: bootstrap de `finora.env`) |
| `finora.env.example` | modelo na raiz; copie para `finora.env` |
| `finora.env` | credenciais reais (sempre local) |

Com `docs/` e `scripts/` no workspace local, rode `scripts/bootstrap-local-workspace.ps1` se `finora.env.example` ou `finora.env` ainda não existirem. O Cursor indexa esses paths via `.cursorignore` mesmo com o Git ignorando.

O desenvolvimento será realizado de forma incremental, dividido em módulos e tarefas independentes.

Cada funcionalidade deverá possuir requisitos definidos, critérios de aceite, implementação documentada e validações antes de sua integração.

A qualidade será acompanhada por testes automatizados, validação funcional e revisão técnica do código.

---

## Status do projeto

<|OPENAI|dcdd1941c6d14b4fae6a365e8a91|CODE|> Em desenvolvimento ativo.

As funcionalidades descritas representam o escopo planejado e poderão ser implementadas progressivamente.

---

## Visão futura

O Finora nasce como uma solução de controle financeiro familiar, mas possui potencial para evoluir para uma plataforma SaaS.

Entre as possibilidades futuras estão:

- Planos de assinatura.
- Recursos avançados de análise financeira.
- Relatórios e indicadores personalizados.
- Integrações com serviços financeiros.
- Melhorias na experiência de utilização.
- Novos recursos de organização e planejamento financeiro.

---

## Licença

Projeto em desenvolvimento. A definição da licença de distribuição será realizada futuramente.