# Bootloader Finance — Simulador financeiro em Java

Aplicação desktop em Java Swing, inspirada no layout enviado: menu lateral verde-escuro, cartões de indicadores, painel de projeção e formulários claros.

## Requisitos
- JDK 17 ou superior
- Visual Studio Code
- Extensões recomendadas: **Extension Pack for Java** e **Maven for Java**

## Como executar no VS Code
1. Extraia o arquivo ZIP.
2. Abra a pasta `bootloader-finance` no VS Code (Arquivo → Abrir Pasta).
3. Aguarde o VS Code importar o projeto Maven.
4. Abra `src/main/java/br/com/bootloader/BootloaderFinance.java`.
5. Clique em **Run** acima do método `main`.

Também é possível executar pelo terminal, dentro da pasta do projeto:
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="br.com.bootloader.BootloaderFinance"
```
Se o comando `exec:java` não estiver disponível, execute pelo botão Run do VS Code ou use:
```bash
mvn package
java -cp target/classes br.com.bootloader.BootloaderFinance
```

## Funcionalidades
- Tela inicial de login com cadastro de contas locais.
- Senhas protegidas com hash PBKDF2 e salt individual.
- Histórico de simulações separado por usuário.
- Calculadora de impacto estimado de contratação e demissão, incluindo folha, encargos, ganhos mensais e custo pontual.
- Gestão de estoque por conta: cadastro, edição e exclusão de produtos, entradas e saídas, estoque mínimo e resumo de unidades e valor.
- Gestão dos horários semanais de funcionamento da loja e registro de ponto de entrada e saída dos funcionários.
- Dashboard com saldo projetado, rentabilidade, prazo e juros acumulados.
- Simulador com investimento inicial, aporte mensal, taxa mensal, prazo e inflação.
- Cenários personalizado, conservador e otimista.
- Cálculo de juros compostos com aportes ao final de cada mês.
- Estimativa de poder de compra descontando a inflação.
- Gráfico de saldo projetado versus total investido.
- Histórico persistido em banco de dados SQLite local (`bootloader-finance.db`).
- Exportação da série mensal para CSV.

## Fórmula usada
A cada mês:
`saldo = saldo * (1 + taxa_mensal) + aporte_mensal`

O valor investido é o capital inicial mais a soma dos aportes. O rendimento é a diferença entre saldo final e total investido.

## Observações
- A taxa mensal deve ser informada em porcentagem. Exemplo: `0.8` significa 0,8% ao mês.
- O prazo aceito é de 1 a 600 meses.
- Os dados são demonstrativos. O aplicativo não consulta bancos nem garante rentabilidade.
- As simulações são persistidas no arquivo `bootloader-finance.db`, criado na pasta onde o aplicativo é executado.
- No primeiro acesso, selecione **Criar conta**. O usuário deve ter de 3 a 32 caracteres e a senha, no mínimo 8 caracteres.
- A calculadora de equipe usa os valores estimados informados pelo usuário; os resultados não substituem o cálculo contábil de encargos ou verbas rescisórias.
