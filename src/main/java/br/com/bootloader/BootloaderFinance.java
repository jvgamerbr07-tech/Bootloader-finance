package br.com.bootloader;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class BootloaderFinance extends JFrame {
    private static final Color NAVY = new Color(10, 35, 28);
    private static final Color GREEN = new Color(20, 125, 82);
    private static final Color LIGHT_GREEN = new Color(229, 245, 237);
    private static final Color BG = new Color(246, 248, 247);
    private static final Color TEXT = new Color(35, 48, 43);
    private static final Color MUTED = new Color(119, 133, 126);
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final List<Simulation> history = new ArrayList<>();
    private final SimulationDatabase database = new SimulationDatabase();
    private final InventoryDatabase inventoryDatabase = new InventoryDatabase();
    private final StoreOperationsDatabase storeOperationsDatabase = new StoreOperationsDatabase();
    private final UserDatabase userDatabase;
    private final AuthUser user;

    private JTextField initialField, monthlyField, rateField, monthsField, inflationField;
    private JComboBox<String> scenarioBox;
    private JTextField employeeCountField, employeeSalaryField, employerCostsField;
    private JTextField employeeRevenueField, oneTimeCostField;
    private JComboBox<String> staffingActionBox;
    private JLabel resultBalance, resultInvested, resultInterest, resultReturn;
    private JLabel dashboardBalance, dashboardGrowth, dashboardMonths, dashboardInterest;
    private JLabel staffingBenefitLabel, staffingCostLabel;
    private JLabel staffingBenefitResult, staffingCostResult, staffingOneTimeResult;
    private JLabel staffingMonthlyResult, staffingYearResult;
    private ProjectionChart projectionChart, dashboardChart;
    private DefaultTableModel historyModel;
    private DefaultTableModel inventoryModel;
    private JTable inventoryTable;
    private JLabel inventoryProductCount, inventoryUnitCount, inventoryValue, inventoryLowStock;
    private DefaultTableModel storeHoursModel, timePunchModel;
    private JTable storeHoursTable;
    private JTextField employeeNameField;

    public BootloaderFinance(AuthUser user, UserDatabase userDatabase) {
        super("Bootloader Finance | Simulador financeiro — " + user.username);
        this.user = user;
        this.userDatabase = userDatabase;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(createSidebar(), BorderLayout.WEST);
        content.setBackground(BG);
        content.add(createDashboard(), "dashboard");
        content.add(createSimulator(), "simulator");
        content.add(createStaffingCalculator(), "staffing");
        content.add(createInventory(), "inventory");
        content.add(createStoreOperations(), "storeOperations");
        content.add(createHistory(), "history");
        content.add(createSettings(), "settings");
        add(content, BorderLayout.CENTER);

        loadHistory();
        loadInventory();
        loadStoreHours();
        loadTimePunches();
        showPage("dashboard");
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(230, 0));
        side.setBackground(NAVY);
        side.setBorder(new EmptyBorder(25, -10, 22, 18));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("Bootloader");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 23));
        JLabel subtitle = new JLabel("FINANCE • SIMULADOR");
        subtitle.setForeground(new Color(145, 177, 161));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 9));
        side.add(brand);
        side.add(Box.createVerticalStrut(4));
        side.add(subtitle);
        side.add(Box.createVerticalStrut(42));

        JLabel menuTitle = new JLabel("MENU PRINCIPAL");
        menuTitle.setForeground(new Color(124, 157, 141));
        menuTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        side.add(menuTitle);
        side.add(Box.createVerticalStrut(12));

        addNavButton(side, "▦   Dashboard", "dashboard");
        addNavButton(side, "◈   Simulador", "simulator");
        addNavButton(side, "♙   Equipe / RH", "staffing");
        addNavButton(side, "▣   Estoque", "inventory");
        addNavButton(side, "◷   Horários e ponto", "storeOperations");
        addNavButton(side, "▤   Histórico", "history");
        addNavButton(side, "⚙   Configurações", "settings");

        side.add(Box.createVerticalGlue());
        JPanel tip = new JPanel();
        tip.setBackground(new Color(24, 57, 45));
        tip.setBorder(new EmptyBorder(14, 12, 14, 12));
        tip.setLayout(new BorderLayout(0, 7));
        JLabel tipTitle = new JLabel("Planeje seu futuro");
        tipTitle.setForeground(Color.WHITE);
        tipTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel tipText = new JLabel("<html><div style='width:155px'>Pequenas decisões hoje podem gerar grandes resultados amanhã.</div></html>");
        tipText.setForeground(new Color(185, 207, 195));
        tipText.setFont(new Font("SansSerif", Font.PLAIN, 10));
        tip.add(tipTitle, BorderLayout.NORTH);
        tip.add(tipText, BorderLayout.CENTER);
        side.add(tip);
        side.add(Box.createVerticalStrut(15));
        JLabel version = new JLabel("BOOTLOADER FINANCE  •  v1.0");
        version.setForeground(new Color(105, 139, 122));
        version.setFont(new Font("SansSerif", Font.PLAIN, 9));
        side.add(version);
        return side;
    }

    private void addNavButton(JPanel side, String label, String page) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        button.setPreferredSize(new Dimension(190, 43));
        button.setForeground(GREEN);
        button.setBackground(LIGHT_GREEN);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setBorder(new EmptyBorder(0, 12, 0, 8));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> showPage(page));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(new Color(210, 235, 220)); }
            public void mouseExited(MouseEvent e) { button.setBackground(LIGHT_GREEN); }
        });
        side.add(button);
        side.add(Box.createVerticalStrut(5));
    }

    private JPanel pageBase(String eyebrow, String title, String description) {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 32, 28, 32));
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel crumb = new JLabel(eyebrow.toUpperCase());
        crumb.setForeground(GREEN);
        crumb.setFont(new Font("SansSerif", Font.BOLD, 10));
        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel desc = new JLabel(description);
        desc.setForeground(MUTED);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        header.add(crumb);
        header.add(Box.createVerticalStrut(7));
        header.add(heading);
        header.add(Box.createVerticalStrut(5));
        header.add(desc);
        page.add(header, BorderLayout.NORTH);
        return page;
    }

    private JPanel createDashboard() {
        JPanel page = pageBase("Visão geral / Dashboard", "Grandes decisões começam com um teste.",
                "Acompanhe seus indicadores e explore possibilidades para o seu futuro financeiro.");
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        JPanel metrics = new JPanel(new GridLayout(1, 4, 12, 0));
        metrics.setOpaque(false);
        dashboardBalance = new JLabel("R$ 0,00");
        dashboardGrowth = new JLabel("+0,00%");
        dashboardMonths = new JLabel("0 meses");
        dashboardInterest = new JLabel("R$ 0,00");
        metrics.add(metricCard("PATRIMÔNIO PROJETADO", dashboardBalance, "Saldo ao final do período"));
        metrics.add(metricCard("RENTABILIDADE ESTIMADA", dashboardGrowth, "Retorno acumulado"));
        metrics.add(metricCard("HORIZONTE", dashboardMonths, "Tempo da simulação"));
        metrics.add(metricCard("JUROS ACUMULADOS", dashboardInterest, "Rendimento estimado"));

        JPanel middle = new JPanel(new GridLayout(1, 2, 12, 0));
        middle.setOpaque(false);
        JPanel chartCard = whiteCard();
        chartCard.setLayout(new BorderLayout(0, 10));
        chartCard.add(sectionTitle("Evolução do patrimônio", "Projeção do saldo ao longo do tempo"), BorderLayout.NORTH);
        dashboardChart = new ProjectionChart();
        chartCard.add(dashboardChart, BorderLayout.CENTER);

        JPanel quick = whiteCard();
        quick.setLayout(new BoxLayout(quick, BoxLayout.Y_AXIS));
        quick.add(sectionTitle("Comece por um cenário", "Ajuste os valores e veja o impacto."));
        quick.add(Box.createVerticalStrut(18));
        JLabel q1 = new JLabel("<html><b>Simule seus investimentos</b><br><span style='color:#77857e'>Informe capital inicial, aportes e taxa.</span></html>");
        q1.setFont(new Font("SansSerif", Font.PLAIN, 13));
        quick.add(q1);
        quick.add(Box.createVerticalStrut(15));
        JButton start = primaryButton("Abrir simulador  →");
        start.setForeground(GREEN);
        start.setBackground(LIGHT_GREEN);
        start.setAlignmentX(Component.LEFT_ALIGNMENT);
        start.addActionListener(e -> showPage("simulator"));
        quick.add(start);
        quick.add(Box.createVerticalStrut(22));
        quick.add(new JSeparator());
        quick.add(Box.createVerticalStrut(18));
        JLabel note = new JLabel("<html><b>Como interpretar?</b><br><span style='color:#77857e'>O resultado é uma estimativa matemática. Taxas e retornos reais podem variar.</span></html>");
        note.setFont(new Font("SansSerif", Font.PLAIN, 12));
        quick.add(note);

        middle.add(chartCard);
        middle.add(quick);

        JPanel bottom = whiteCard();
        bottom.setLayout(new BorderLayout());
        bottom.add(sectionTitle("Sua próxima decisão", "Faça uma simulação para atualizar os indicadores."), BorderLayout.CENTER);

        body.add(metrics, BorderLayout.NORTH);
        body.add(middle, BorderLayout.CENTER);
        body.add(bottom, BorderLayout.SOUTH);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel metricCard(String title, JLabel value, String hint) {
        return metricCard(new JLabel(title), value, hint);
    }

    private JPanel metricCard(JLabel title, JLabel value, String hint) {
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        title.setForeground(MUTED);
        title.setFont(new Font("SansSerif", Font.BOLD, 9));
        value.setForeground(TEXT);
        value.setFont(new Font("SansSerif", Font.BOLD, 21));
        JLabel h = new JLabel(hint);
        h.setForeground(MUTED);
        h.setFont(new Font("SansSerif", Font.PLAIN, 10));
        card.add(title);
        card.add(Box.createVerticalStrut(13));
        card.add(value);
        card.add(Box.createVerticalStrut(8));
        card.add(h);
        return card;
    }

    private JPanel createSimulator() {
        JPanel page = pageBase("Ferramentas / Simulador", "Configure seu cenário.",
                "Preencha os dados abaixo para projetar a evolução do seu dinheiro.");
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);

        JPanel form = whiteCard();
        form.setPreferredSize(new Dimension(330, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(sectionTitle("Dados da simulação", "Você pode alterar os valores quando quiser."));
        form.add(Box.createVerticalStrut(18));

        initialField = addField(form, "Investimento inicial (R$)", "10000");
        monthlyField = addField(form, "Aporte mensal (R$)", "500");
        rateField = addField(form, "Taxa de juros mensal (%)", "0.8");
        monthsField = addField(form, "Prazo (meses)", "36");
        inflationField = addField(form, "Inflação mensal estimada (%)", "0.3");

        JLabel scenarioLabel = fieldLabel("Cenário de rentabilidade");
        scenarioBox = new JComboBox<>(new String[]{"Personalizado", "Conservador (-20% da taxa)", "Otimista (+20% da taxa)"});
        styleCombo(scenarioBox);
        form.add(scenarioLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(scenarioBox);
        form.add(Box.createVerticalStrut(18));

        JButton calculate = primaryButton("Calcular simulação");
        calculate.setForeground(GREEN);
        calculate.setBackground(LIGHT_GREEN);
        calculate.setAlignmentX(Component.LEFT_ALIGNMENT);
        calculate.addActionListener(e -> calculateSimulation());
        form.add(calculate);
        form.add(Box.createVerticalStrut(9));
        JButton reset = secondaryButton("Restaurar valores");
        reset.setAlignmentX(Component.LEFT_ALIGNMENT);
        reset.addActionListener(e -> {
            initialField.setText("10000"); monthlyField.setText("500");
            rateField.setText("0.8"); monthsField.setText("36"); inflationField.setText("0.3");
            scenarioBox.setSelectedIndex(0);
        });
        form.add(reset);

        JPanel results = new JPanel(new BorderLayout(0, 13));
        results.setOpaque(false);
        JPanel resultMetrics = new JPanel(new GridLayout(2, 2, 10, 10));
        resultMetrics.setOpaque(false);
        resultBalance = new JLabel("—");
        resultInvested = new JLabel("—");
        resultInterest = new JLabel("—");
        resultReturn = new JLabel("—");
        resultMetrics.add(metricCard("SALDO FINAL", resultBalance, "Valor projetado"));
        resultMetrics.add(metricCard("TOTAL INVESTIDO", resultInvested, "Capital + aportes"));
        resultMetrics.add(metricCard("JUROS GANHOS", resultInterest, "Rendimento nominal"));
        resultMetrics.add(metricCard("PODER DE COMPRA", resultReturn, "Saldo descontada a inflação"));

        JPanel chart = whiteCard();
        chart.setLayout(new BorderLayout(0, 8));
        chart.add(sectionTitle("Projeção financeira", "Comparação entre valor investido e saldo acumulado"), BorderLayout.NORTH);
        projectionChart = new ProjectionChart();
        chart.add(projectionChart, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton save = secondaryButton("Salvar no histórico");
        save.addActionListener(e -> saveCurrentSimulation());
        JButton export = secondaryButton("Exportar CSV");
        export.addActionListener(e -> exportCsv());
        actions.add(save);
        actions.add(export);

        results.add(resultMetrics, BorderLayout.NORTH);
        results.add(chart, BorderLayout.CENTER);
        results.add(actions, BorderLayout.SOUTH);

        body.add(form, BorderLayout.WEST);
        body.add(results, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel createStaffingCalculator() {
        JPanel page = pageBase("Ferramentas / Equipe", "Impacto de contratações e demissões.",
                "Estime como a mudança no quadro de funcionários afeta custos e ganhos.");
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);

        JPanel form = whiteCard();
        form.setPreferredSize(new Dimension(360, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(sectionTitle("Dados da equipe", "Informe seus custos e ganhos estimados por empregado."));
        form.add(Box.createVerticalStrut(18));

        staffingActionBox = new JComboBox<>(new String[]{"Contratar", "Demitir"});
        styleCombo(staffingActionBox);
        addComboField(form, "Ação", staffingActionBox);
        employeeCountField = addField(form, "Quantidade de empregados", "1");
        employeeSalaryField = addField(form, "Salário bruto mensal por empregado (R$)", "3000");
        employerCostsField = addField(form, "Encargos e benefícios sobre a folha (%)", "30");
        employeeRevenueField = addField(form, "Ganho/receita mensal estimado por empregado (R$)", "5000");
        oneTimeCostField = addField(form, "Custo pontual por empregado (R$)", "0");

        JButton calculate = primaryButton("Calcular impacto");
        calculate.setForeground(GREEN);
        calculate.setBackground(LIGHT_GREEN);
        calculate.setAlignmentX(Component.LEFT_ALIGNMENT);
        calculate.addActionListener(e -> calculateStaffingImpact());
        form.add(calculate);

        JPanel results = whiteCard();
        results.setLayout(new BorderLayout(0, 14));
        results.add(sectionTitle("Resultado estimado",
                "Contratação: compara receita com folha. Demissão: compara folha economizada com receita perdida."),
                BorderLayout.NORTH);
        JPanel metrics = new JPanel(new GridLayout(0, 2, 10, 10));
        metrics.setOpaque(false);
        staffingBenefitResult = new JLabel("—");
        staffingCostResult = new JLabel("—");
        staffingOneTimeResult = new JLabel("—");
        staffingMonthlyResult = new JLabel("—");
        staffingYearResult = new JLabel("—");
        staffingBenefitLabel = new JLabel("GANHO MENSAL ESTIMADO");
        staffingCostLabel = new JLabel("CUSTO MENSAL ESTIMADO");
        metrics.add(metricCard(staffingBenefitLabel, staffingBenefitResult,
                "Receita na contratação ou folha economizada na demissão"));
        metrics.add(metricCard(staffingCostLabel, staffingCostResult,
                "Folha na contratação ou receita perdida na demissão"));
        metrics.add(metricCard("CUSTO PONTUAL TOTAL", staffingOneTimeResult,
                "Admissão ou desligamento para o grupo informado"));
        metrics.add(metricCard("IMPACTO LÍQUIDO MENSAL", staffingMonthlyResult,
                "Ganho mensal menos custo mensal"));
        metrics.add(metricCard("IMPACTO LÍQUIDO NO 1º ANO", staffingYearResult,
                "12 meses de impacto menos o custo pontual"));
        results.add(metrics, BorderLayout.CENTER);

        JLabel assumptions = new JLabel("<html><div style='width:440px'>" +
                "Estimativa simplificada: encargos e benefícios são aplicados como percentual do salário. " +
                "O custo pontual representa admissão ou desligamento por empregado. " +
                "Não inclui impostos específicos, multas, aviso prévio ou variações reais de produtividade; " +
                "informe esses valores nas estimativas para aproximar o resultado.</div></html>");
        assumptions.setForeground(MUTED);
        assumptions.setFont(new Font("SansSerif", Font.PLAIN, 11));
        assumptions.setBorder(new EmptyBorder(10, 4, 4, 4));
        results.add(assumptions, BorderLayout.SOUTH);

        staffingActionBox.addActionListener(e -> {
            updateStaffingLabels();
            staffingBenefitResult.setText("—");
            staffingCostResult.setText("—");
            staffingOneTimeResult.setText("—");
            staffingMonthlyResult.setText("—");
            staffingYearResult.setText("—");
        });
        body.add(form, BorderLayout.WEST);
        body.add(results, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private void addComboField(JPanel panel, String labelText, JComboBox<String> combo) {
        panel.add(fieldLabel(labelText));
        panel.add(Box.createVerticalStrut(6));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(combo);
        panel.add(Box.createVerticalStrut(12));
    }

    private void updateStaffingLabels() {
        boolean hiring = staffingActionBox.getSelectedIndex() == 0;
        staffingBenefitLabel.setText(hiring ? "GANHO MENSAL ESTIMADO" : "ECONOMIA MENSAL ESTIMADA");
        staffingCostLabel.setText(hiring ? "CUSTO MENSAL ESTIMADO" : "PERDA MENSAL ESTIMADA");
    }

    private void calculateStaffingImpact() {
        try {
            int employeeCount = Integer.parseInt(employeeCountField.getText().trim());
            double salary = parseNumber(employeeSalaryField.getText());
            double employerCostsPercent = parseNumber(employerCostsField.getText());
            double estimatedRevenue = parseNumber(employeeRevenueField.getText());
            double oneTimeCost = parseNumber(oneTimeCostField.getText());

            if (employeeCount < 1 || employeeCount > 100_000) {
                throw new IllegalArgumentException("A quantidade deve estar entre 1 e 100.000 empregados.");
            }
            if (!Double.isFinite(salary) || !Double.isFinite(employerCostsPercent)
                    || !Double.isFinite(estimatedRevenue) || !Double.isFinite(oneTimeCost)
                    || salary < 0 || employerCostsPercent < 0 || estimatedRevenue < 0 || oneTimeCost < 0) {
                throw new IllegalArgumentException("Informe valores numéricos válidos e não negativos.");
            }

            double payrollPerEmployee = salary * (1 + employerCostsPercent / 100);
            double payroll = payrollPerEmployee * employeeCount;
            double revenue = estimatedRevenue * employeeCount;
            double oneTimeTotal = oneTimeCost * employeeCount;
            boolean hiring = staffingActionBox.getSelectedIndex() == 0;
            double benefit = hiring ? revenue : payroll;
            double cost = hiring ? payroll : revenue;
            double monthlyImpact = benefit - cost;
            double firstYearImpact = monthlyImpact * 12 - oneTimeTotal;

            if (!Double.isFinite(benefit) || !Double.isFinite(cost)
                    || !Double.isFinite(monthlyImpact) || !Double.isFinite(firstYearImpact)) {
                throw new IllegalArgumentException("Os valores informados são grandes demais para calcular.");
            }

            updateStaffingLabels();
            staffingBenefitResult.setText(currency.format(benefit));
            staffingCostResult.setText(currency.format(cost));
            staffingOneTimeResult.setText(currency.format(oneTimeTotal));
            staffingMonthlyResult.setText(formatImpact(monthlyImpact));
            staffingMonthlyResult.setForeground(monthlyImpact >= 0 ? GREEN : new Color(180, 55, 55));
            staffingYearResult.setText(formatImpact(firstYearImpact));
            staffingYearResult.setForeground(firstYearImpact >= 0 ? GREEN : new Color(180, 55, 55));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Confira a quantidade e os valores informados.",
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Não foi possível calcular",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private JPanel createInventory() {
        JPanel page = pageBase("Gestão / Estoque", "Controle seus produtos.",
                "Acompanhe quantidades, valores e produtos que precisam de reposição.");
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        JPanel metrics = new JPanel(new GridLayout(1, 4, 10, 0));
        metrics.setOpaque(false);
        inventoryProductCount = new JLabel("0");
        inventoryUnitCount = new JLabel("0");
        inventoryValue = new JLabel(currency.format(0));
        inventoryLowStock = new JLabel("0");
        metrics.add(metricCard("PRODUTOS CADASTRADOS", inventoryProductCount, "Itens diferentes"));
        metrics.add(metricCard("UNIDADES EM ESTOQUE", inventoryUnitCount, "Volume total disponível"));
        metrics.add(metricCard("VALOR DO ESTOQUE", inventoryValue, "Quantidade × valor unitário"));
        metrics.add(metricCard("ESTOQUE BAIXO", inventoryLowStock, "No mínimo definido ou abaixo"));

        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(sectionTitle("Produtos", "Cadastre itens e registre movimentações de entrada e saída."), BorderLayout.NORTH);
        inventoryModel = new DefaultTableModel(
                new Object[]{"ID", "Produto", "Categoria", "Quantidade", "Mínimo", "Valor unitário", "Situação"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        inventoryTable = new JTable(inventoryModel);
        inventoryTable.setRowHeight(32);
        inventoryTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        inventoryTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        inventoryTable.getTableHeader().setBackground(new Color(240, 245, 242));
        inventoryTable.setGridColor(new Color(232, 238, 234));
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.getColumnModel().getColumn(0).setMinWidth(0);
        inventoryTable.getColumnModel().getColumn(0).setMaxWidth(0);
        inventoryTable.getColumnModel().getColumn(0).setPreferredWidth(0);
        card.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton add = secondaryButton("Novo produto");
        add.addActionListener(e -> showInventoryProductDialog(null));
        JButton edit = secondaryButton("Editar");
        edit.addActionListener(e -> editSelectedInventoryProduct());
        JButton stockIn = secondaryButton("Entrada +");
        stockIn.addActionListener(e -> adjustSelectedInventory(true));
        JButton stockOut = secondaryButton("Saída −");
        stockOut.addActionListener(e -> adjustSelectedInventory(false));
        JButton remove = secondaryButton("Excluir");
        remove.addActionListener(e -> deleteSelectedInventoryProduct());
        actions.add(add);
        actions.add(edit);
        actions.add(stockIn);
        actions.add(stockOut);
        actions.add(remove);
        card.add(actions, BorderLayout.SOUTH);

        body.add(metrics, BorderLayout.NORTH);
        body.add(card, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private void showInventoryProductDialog(InventoryProduct product) {
        JTextField name = new JTextField(product == null ? "" : product.name);
        JTextField category = new JTextField(product == null ? "" : product.category);
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(
                product == null ? 0 : product.quantity, 0, 1_000_000_000, 1));
        JSpinner minimum = new JSpinner(new SpinnerNumberModel(
                product == null ? 0 : product.minimumQuantity, 0, 1_000_000_000, 1));
        JTextField unitPrice = new JTextField(product == null ? "0" : Double.toString(product.unitPrice));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nome do produto"));
        form.add(name);
        form.add(new JLabel("Categoria"));
        form.add(category);
        form.add(new JLabel("Quantidade atual"));
        form.add(quantity);
        form.add(new JLabel("Estoque mínimo"));
        form.add(minimum);
        form.add(new JLabel("Valor unitário (R$)"));
        form.add(unitPrice);

        int option = JOptionPane.showConfirmDialog(this, form,
                product == null ? "Cadastrar produto" : "Editar produto",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String productName = name.getText().trim();
            String productCategory = category.getText().trim();
            int currentQuantity = (Integer) quantity.getValue();
            int minimumQuantity = (Integer) minimum.getValue();
            double price = parseNumber(unitPrice.getText());
            if (productName.isEmpty()) {
                throw new IllegalArgumentException("Informe o nome do produto.");
            }
            if (!Double.isFinite(price) || price < 0 || !Double.isFinite(price * currentQuantity)) {
                throw new IllegalArgumentException("Informe um valor unitário válido e não negativo.");
            }

            InventoryProduct saved = new InventoryProduct(product == null ? 0 : product.id, productName,
                    productCategory.isEmpty() ? "Sem categoria" : productCategory,
                    currentQuantity, minimumQuantity, price);
            if (product == null) {
                inventoryDatabase.insert(saved, user.id);
            } else {
                inventoryDatabase.update(saved, user.id);
            }
            loadInventory();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe um valor unitário numérico válido.",
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError("não foi possível salvar o produto", ex);
        }
    }

    private void editSelectedInventoryProduct() {
        int row = inventoryTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto para editar.",
                    "Nenhum produto selecionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = inventoryTable.convertRowIndexToModel(row);
        InventoryProduct product = new InventoryProduct(
                ((Number) inventoryModel.getValueAt(modelRow, 0)).longValue(),
                (String) inventoryModel.getValueAt(modelRow, 1),
                (String) inventoryModel.getValueAt(modelRow, 2),
                ((Number) inventoryModel.getValueAt(modelRow, 3)).intValue(),
                ((Number) inventoryModel.getValueAt(modelRow, 4)).intValue(),
                ((Number) inventoryModel.getValueAt(modelRow, 5)).doubleValue());
        showInventoryProductDialog(product);
    }

    private void adjustSelectedInventory(boolean stockIn) {
        int row = inventoryTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto para movimentar o estoque.",
                    "Nenhum produto selecionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = inventoryTable.convertRowIndexToModel(row);
        long productId = ((Number) inventoryModel.getValueAt(modelRow, 0)).longValue();
        String productName = (String) inventoryModel.getValueAt(modelRow, 1);
        JSpinner amount = new JSpinner(new SpinnerNumberModel(1, 1, 1_000_000_000, 1));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Produto"));
        form.add(new JLabel(productName));
        form.add(new JLabel("Quantidade"));
        form.add(amount);
        int option = JOptionPane.showConfirmDialog(this, form,
                stockIn ? "Entrada de estoque" : "Saída de estoque",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }
        int change = (Integer) amount.getValue() * (stockIn ? 1 : -1);
        try {
            if (!inventoryDatabase.adjustQuantity(productId, user.id, change)) {
                JOptionPane.showMessageDialog(this,
                        "A movimentação deve manter o estoque entre zero e 1.000.000.000 unidades.",
                        "Quantidade inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            loadInventory();
        } catch (SQLException ex) {
            showDatabaseError("não foi possível movimentar o estoque", ex);
        }
    }

    private void deleteSelectedInventoryProduct() {
        int row = inventoryTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto para excluir.",
                    "Nenhum produto selecionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = inventoryTable.convertRowIndexToModel(row);
        long productId = ((Number) inventoryModel.getValueAt(modelRow, 0)).longValue();
        String productName = (String) inventoryModel.getValueAt(modelRow, 1);
        int option = JOptionPane.showConfirmDialog(this,
                "Deseja excluir o produto \"" + productName + "\"?",
                "Excluir produto", JOptionPane.YES_NO_OPTION);
        if (option != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            inventoryDatabase.delete(productId, user.id);
            loadInventory();
        } catch (SQLException ex) {
            showDatabaseError("não foi possível excluir o produto", ex);
        }
    }

    private void loadInventory() {
        try {
            List<InventoryProduct> products = inventoryDatabase.findAll(user.id);
            inventoryModel.setRowCount(0);
            long totalUnits = 0;
            double totalValue = 0;
            int lowStockCount = 0;
            for (InventoryProduct product : products) {
                boolean lowStock = product.quantity <= product.minimumQuantity;
                totalUnits += product.quantity;
                totalValue += product.quantity * product.unitPrice;
                if (lowStock) {
                    lowStockCount++;
                }
                inventoryModel.addRow(new Object[]{product.id, product.name, product.category, product.quantity,
                        product.minimumQuantity, product.unitPrice, lowStock ? "Repor" : "Disponível"});
            }
            inventoryProductCount.setText(Integer.toString(products.size()));
            inventoryUnitCount.setText(Long.toString(totalUnits));
            inventoryValue.setText(currency.format(totalValue));
            inventoryLowStock.setText(Integer.toString(lowStockCount));
        } catch (SQLException ex) {
            showDatabaseError("não foi possível carregar o estoque", ex);
        }
    }

    private JPanel createStoreOperations() {
        JPanel page = pageBase("Gestão / Operação da loja", "Horários e ponto dos funcionários.",
                "Configure os dias e horários de atendimento e registre entradas e saídas.");
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.addTab("Horário da loja", createStoreHoursPanel());
        tabs.addTab("Ponto dos funcionários", createTimePunchPanel());
        page.add(tabs, BorderLayout.CENTER);
        return page;
    }

    private JPanel createStoreHoursPanel() {
        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(sectionTitle("Funcionamento semanal", "Defina os dias e horários em que a loja atende."), BorderLayout.NORTH);
        storeHoursModel = new DefaultTableModel(new Object[]{"Dia", "Situação", "Abertura", "Fechamento", "Dia da semana"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        storeHoursTable = new JTable(storeHoursModel);
        styleDataTable(storeHoursTable);
        storeHoursTable.getColumnModel().getColumn(4).setMinWidth(0);
        storeHoursTable.getColumnModel().getColumn(4).setMaxWidth(0);
        storeHoursTable.getColumnModel().getColumn(4).setPreferredWidth(0);
        card.add(new JScrollPane(storeHoursTable), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        JButton edit = secondaryButton("Editar dia selecionado");
        edit.addActionListener(e -> editSelectedStoreHours());
        footer.add(edit);
        card.add(footer, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTimePunchPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel punchCard = whiteCard();
        punchCard.setLayout(new BorderLayout(0, 12));
        punchCard.add(sectionTitle("Registrar ponto", "Use o mesmo nome do funcionário para registrar entrada e saída."), BorderLayout.NORTH);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        form.setOpaque(false);
        form.add(fieldLabel("Nome do funcionário"));
        employeeNameField = new JTextField(22);
        employeeNameField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        employeeNameField.setPreferredSize(new Dimension(220, 36));
        form.add(employeeNameField);
        JButton entry = secondaryButton("Registrar entrada");
        entry.addActionListener(e -> registerTimePunch(true));
        JButton exit = secondaryButton("Registrar saída");
        exit.addActionListener(e -> registerTimePunch(false));
        form.add(entry);
        form.add(exit);
        punchCard.add(form, BorderLayout.CENTER);

        JPanel historyCard = whiteCard();
        historyCard.setLayout(new BorderLayout(0, 12));
        historyCard.add(sectionTitle("Registros recentes", "Os registros de ponto são salvos com data e hora."), BorderLayout.NORTH);
        timePunchModel = new DefaultTableModel(
                new Object[]{"Funcionário", "Data", "Entrada", "Saída"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(timePunchModel);
        styleDataTable(table);
        historyCard.add(new JScrollPane(table), BorderLayout.CENTER);

        panel.add(punchCard, BorderLayout.NORTH);
        panel.add(historyCard, BorderLayout.CENTER);
        return panel;
    }

    private void styleDataTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(240, 245, 242));
        table.setGridColor(new Color(232, 238, 234));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void editSelectedStoreHours() {
        int selectedRow = storeHoursTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um dia para editar.",
                    "Nenhum dia selecionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int row = storeHoursTable.convertRowIndexToModel(selectedRow);
        int day = ((Number) storeHoursModel.getValueAt(row, 4)).intValue();
        boolean isOpen = "Aberta".equals(storeHoursModel.getValueAt(row, 1));
        JCheckBox open = new JCheckBox("Loja aberta neste dia", isOpen);
        JTextField opensAt = new JTextField((String) storeHoursModel.getValueAt(row, 2));
        JTextField closesAt = new JTextField((String) storeHoursModel.getValueAt(row, 3));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Dia"));
        form.add(new JLabel(weekdayName(day)));
        form.add(new JLabel("Funcionamento"));
        form.add(open);
        form.add(new JLabel("Abertura (HH:mm)"));
        form.add(opensAt);
        form.add(new JLabel("Fechamento (HH:mm)"));
        form.add(closesAt);
        int option = JOptionPane.showConfirmDialog(this, form, "Editar horário da loja",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            LocalTime openingTime = LocalTime.parse(opensAt.getText().trim());
            LocalTime closingTime = LocalTime.parse(closesAt.getText().trim());
            if (open.isSelected() && !closingTime.isAfter(openingTime)) {
                throw new IllegalArgumentException("O fechamento deve ser depois da abertura.");
            }
            storeOperationsDatabase.saveHours(user.id, day, open.isSelected(), openingTime, closingTime);
            loadStoreHours();
        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Informe os horários no formato HH:mm, por exemplo 09:00.",
                    "Horário inválido", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Horário inválido", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError("não foi possível salvar o horário", ex);
        }
    }

    private void loadStoreHours() {
        try {
            storeOperationsDatabase.ensureDefaultHours(user.id);
            storeHoursModel.setRowCount(0);
            for (StoreHours hours : storeOperationsDatabase.findHours(user.id)) {
                storeHoursModel.addRow(new Object[]{weekdayName(hours.dayOfWeek),
                        hours.open ? "Aberta" : "Fechada",
                        hours.openingTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                        hours.closingTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                        hours.dayOfWeek});
            }
        } catch (SQLException ex) {
            showDatabaseError("não foi possível carregar os horários", ex);
        }
    }

    private String weekdayName(int day) {
        String[] names = {"", "Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira",
                "Sexta-feira", "Sábado", "Domingo"};
        return names[day];
    }

    private void registerTimePunch(boolean entry) {
        String employeeName = employeeNameField.getText().trim();
        if (employeeName.isEmpty() || employeeName.length() > 80) {
            JOptionPane.showMessageDialog(this, "Informe um nome de funcionário com até 80 caracteres.",
                    "Nome inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            boolean recorded = entry
                    ? storeOperationsDatabase.clockIn(user.id, employeeName, LocalDateTime.now())
                    : storeOperationsDatabase.clockOut(user.id, employeeName, LocalDateTime.now());
            if (!recorded) {
                JOptionPane.showMessageDialog(this, entry
                                ? "Este funcionário já tem uma entrada sem saída registrada."
                                : "Não há uma entrada sem saída para este funcionário.",
                        "Ponto não registrado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            loadTimePunches();
            JOptionPane.showMessageDialog(this, entry
                            ? "Entrada registrada com sucesso."
                            : "Saída registrada com sucesso.",
                    "Ponto registrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError("não foi possível registrar o ponto", ex);
        }
    }

    private void loadTimePunches() {
        try {
            timePunchModel.setRowCount(0);
            DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");
            for (TimePunch punch : storeOperationsDatabase.findTimePunches(user.id)) {
                timePunchModel.addRow(new Object[]{punch.employeeName,
                        punch.entryTime.toLocalDate().format(dateFormat),
                        punch.entryTime.toLocalTime().format(timeFormat),
                        punch.exitTime == null ? "Pendente" : punch.exitTime.toLocalTime().format(timeFormat)});
            }
        } catch (SQLException ex) {
            showDatabaseError("não foi possível carregar os registros de ponto", ex);
        }
    }

    private String formatImpact(double value) {
        return (value > 0 ? "+" : "") + currency.format(value);
    }

    private JTextField addField(JPanel panel, String label, String value) {
        panel.add(fieldLabel(label));
        panel.add(Box.createVerticalStrut(6));
        JTextField field = new JTextField(value);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setPreferredSize(new Dimension(250, 36));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT);
        field.setBackground(new Color(250, 252, 251));
        field.setBorder(new CompoundBorder(new LineBorder(new Color(222, 231, 226)), new EmptyBorder(7, 9, 7, 9)));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
        return field;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(74, 91, 82));
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        return label;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        combo.setPreferredSize(new Dimension(260, 36));
        combo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        combo.setBackground(Color.WHITE);
    }

    private JPanel createHistory() {
        JPanel page = pageBase("Dados / Histórico", "Suas simulações anteriores.",
                "Consulte os cenários que você calculou e salvou nesta sessão.");
        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(0, 12));
        historyModel = new DefaultTableModel(new Object[]{"Data", "Cenário", "Investimento", "Saldo final", "Juros"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(historyModel);
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(240, 245, 242));
        table.setGridColor(new Color(232, 238, 234));
        card.add(sectionTitle("Simulações salvas", "Os dados ficam armazenados no banco SQLite local."), BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton clear = secondaryButton("Limpar histórico");
        clear.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(this, "Deseja apagar todas as simulações salvas?",
                    "Limpar histórico", JOptionPane.YES_NO_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                try {
                    database.clear(user.id);
                    history.clear();
                    historyModel.setRowCount(0);
                } catch (SQLException ex) {
                    showDatabaseError("não foi possível limpar", ex);
                }
            }
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.add(clear);
        card.add(footer, BorderLayout.SOUTH);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel createSettings() {
        JPanel page = pageBase("Sistema / Configurações", "Preferências do simulador.",
                "Informações e premissas utilizadas nos cálculos.");
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(sectionTitle("Sobre o Bootloader Finance", "Simulador educacional de planejamento financeiro."));
        card.add(Box.createVerticalStrut(20));
        addInfo(card, "Método de cálculo", "Juros compostos com capitalização mensal e aportes ao final de cada mês.");
        addInfo(card, "Inflação", "A inflação informada é aplicada de forma composta para estimar o poder de compra futuro.");
        addInfo(card, "Cenários", "Conservador reduz a taxa mensal em 20%; otimista aumenta a taxa em 20%.");
        addInfo(card, "Privacidade", "O aplicativo não acessa contas bancárias nem envia seus dados para a internet.");
        addInfo(card, "Armazenamento", "O histórico é salvo localmente no banco SQLite bootloader-finance.db.");
        addInfo(card, "Limitação", "As projeções são estimativas e não representam garantia de rentabilidade.");
        card.add(Box.createVerticalStrut(8));
        JButton logout = secondaryButton("Sair da conta");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(this, "Deseja sair da conta?",
                    "Sair da conta", JOptionPane.YES_NO_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                dispose();
                showLogin(userDatabase);
            }
        });
        card.add(logout);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private void addInfo(JPanel panel, String title, String desc) {
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 13));
        t.setForeground(TEXT);
        JLabel d = new JLabel("<html><div style='width:800px;color:#77857e'>" + desc + "</div></html>");
        d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(t);
        panel.add(Box.createVerticalStrut(5));
        panel.add(d);
        panel.add(Box.createVerticalStrut(18));
    }

    private JPanel whiteCard() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(230, 236, 232)), new EmptyBorder(17, 17, 17, 17)));
        return p;
    }

    private JPanel sectionTitle(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setForeground(TEXT);
        t.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel s = new JLabel(subtitle);
        s.setForeground(MUTED);
        s.setFont(new Font("SansSerif", Font.PLAIN, 10));
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    private JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(Color.WHITE);
        b.setBackground(GREEN);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 15, 10, 15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(GREEN);
        b.setBackground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(new LineBorder(new Color(202, 220, 210)), new EmptyBorder(8, 12, 8, 12)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showPage(String page) {
        cardLayout.show(content, page);
    }

    private Simulation lastSimulation;

    private void calculateSimulation() {
        try {
            double initial = parseNumber(initialField.getText());
            double monthly = parseNumber(monthlyField.getText());
            double rate = parseNumber(rateField.getText()) / 100.0;
            int months = Integer.parseInt(monthsField.getText().trim());
            double inflation = parseNumber(inflationField.getText()) / 100.0;

            if (initial < 0 || monthly < 0 || rate < 0 || inflation < 0 || months < 1 || months > 600) {
                throw new IllegalArgumentException("Use valores não negativos e prazo entre 1 e 600 meses.");
            }

            String scenario = (String) scenarioBox.getSelectedItem();
            if (scenario.startsWith("Conservador")) rate *= 0.80;
            if (scenario.startsWith("Otimista")) rate *= 1.20;

            double balance = initial;
            double invested = initial;
            List<Double> balances = new ArrayList<>();
            List<Double> investments = new ArrayList<>();
            balances.add(balance);
            investments.add(invested);

            for (int i = 1; i <= months; i++) {
                balance = balance * (1 + rate) + monthly;
                invested += monthly;
                balances.add(balance);
                investments.add(invested);
            }

            double interest = balance - invested;
            double realBalance = balance / Math.pow(1 + inflation, months);
            double totalReturn = invested == 0 ? 0 : ((balance / invested) - 1) * 100;

            lastSimulation = new Simulation(LocalDateTime.now(), scenario, initial, monthly, rate,
                    inflation, months, invested, balance, interest, realBalance, totalReturn, balances, investments);

            resultBalance.setText(currency.format(balance));
            resultInvested.setText(currency.format(invested));
            resultInterest.setText(currency.format(interest));
            resultReturn.setText(currency.format(realBalance));
            dashboardBalance.setText(currency.format(balance));
            dashboardGrowth.setText(String.format(Locale.forLanguageTag("pt-BR"), "+%.2f%%", totalReturn));
            dashboardMonths.setText(months + " meses");
            dashboardInterest.setText(currency.format(interest));
            projectionChart.setData(balances, investments);
            dashboardChart.setData(balances, investments);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Confira os campos: utilize números válidos. Para decimais, use ponto ou vírgula.",
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Não foi possível calcular", JOptionPane.WARNING_MESSAGE);
        }
    }

    private double parseNumber(String value) {
        return Double.parseDouble(value.trim().replace(",", "."));
    }

    private void saveCurrentSimulation() {
        if (lastSimulation == null) {
            JOptionPane.showMessageDialog(this, "Calcule uma simulação antes de salvar.");
            return;
        }
        try {
            database.insert(lastSimulation, user.id);
            history.add(lastSimulation);
            addHistoryRow(lastSimulation);
            JOptionPane.showMessageDialog(this, "Simulação salva no banco de dados.");
        } catch (SQLException ex) {
            showDatabaseError("não foi possível salvar", ex);
        }
    }

    private void loadHistory() {
        try {
            history.clear();
            history.addAll(database.findAll(user.id));
            historyModel.setRowCount(0);
            for (Simulation simulation : history) {
                addHistoryRow(simulation);
            }
        } catch (SQLException ex) {
            showDatabaseError("não foi possível carregar", ex);
        }
    }

    private void addHistoryRow(Simulation simulation) {
        historyModel.addRow(new Object[]{
                simulation.date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                simulation.scenario,
                currency.format(simulation.invested),
                currency.format(simulation.balance),
                currency.format(simulation.interest)
        });
    }

    private void showDatabaseError(String action, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Erro no banco de dados: " + action + ".\n" + ex.getMessage(),
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
    }

    private void exportCsv() {
        if (lastSimulation == null) {
            JOptionPane.showMessageDialog(this, "Calcule uma simulação antes de exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("simulacao-financeira.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
                writer.println("mes,valor_investido,saldo_projetado");
                for (int i = 0; i < lastSimulation.balances.size(); i++) {
                    writer.printf(Locale.US, "%d,%.2f,%.2f%n", i,
                            lastSimulation.investments.get(i), lastSimulation.balances.get(i));
                }
                JOptionPane.showMessageDialog(this, "Arquivo CSV exportado com sucesso.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao exportar: " + ex.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static class AuthUser {
        final long id;
        final String username;

        AuthUser(long id, String username) {
            this.id = id;
            this.username = username;
        }
    }

    private static class UserDatabase {
        private static final String URL = "jdbc:sqlite:bootloader-finance.db";
        private static final int PASSWORD_ITERATIONS = 120_000;
        private static final int SALT_LENGTH = 16;
        private static final int HASH_LENGTH = 32;
        private static final SecureRandom SECURE_RANDOM = new SecureRandom();

        UserDatabase() throws SQLException {
            try (Connection connection = DriverManager.getConnection(URL);
                 Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "username TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                        "password_salt BLOB NOT NULL, password_hash BLOB NOT NULL, " +
                        "password_iterations INTEGER NOT NULL)");
            }
        }

        AuthUser authenticate(String username, char[] password) throws SQLException {
            String normalizedUsername = username.trim();
            try (Connection connection = DriverManager.getConnection(URL);
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT id, username, password_salt, password_hash, password_iterations " +
                         "FROM users WHERE username = ? COLLATE NOCASE")) {
                statement.setString(1, normalizedUsername);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        return null;
                    }
                    byte[] salt = result.getBytes("password_salt");
                    byte[] expectedHash = result.getBytes("password_hash");
                    byte[] actualHash = hashPassword(password, salt, result.getInt("password_iterations"));
                    if (!MessageDigest.isEqual(expectedHash, actualHash)) {
                        return null;
                    }
                    return new AuthUser(result.getLong("id"), result.getString("username"));
                }
            }
        }

        AuthUser register(String username, char[] password) throws SQLException {
            byte[] salt = new byte[SALT_LENGTH];
            SECURE_RANDOM.nextBytes(salt);
            byte[] passwordHash = hashPassword(password, salt, PASSWORD_ITERATIONS);
            try (Connection connection = DriverManager.getConnection(URL);
                 PreparedStatement statement = connection.prepareStatement(
                         "INSERT INTO users (username, password_salt, password_hash, password_iterations) " +
                         "VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, username.trim());
                statement.setBytes(2, salt);
                statement.setBytes(3, passwordHash);
                statement.setInt(4, PASSWORD_ITERATIONS);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Não foi possível criar a conta.");
                    }
                    return new AuthUser(keys.getLong(1), username.trim());
                }
            }
        }

        private static byte[] hashPassword(char[] password, byte[] salt, int iterations) throws SQLException {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, HASH_LENGTH * 8);
            try {
                return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
            } catch (GeneralSecurityException ex) {
                throw new SQLException("Não foi possível proteger a senha.", ex);
            } finally {
                spec.clearPassword();
            }
        }
    }

    private static class LoginDialog extends JDialog {
        private static final Color LOGIN_GREEN = new Color(20, 125, 82);
        private static final Color LOGIN_NAVY = new Color(10, 35, 28);
        private final UserDatabase database;
        private final CardLayout cardLayout = new CardLayout();
        private final JPanel cardPanel = new JPanel(cardLayout);
        private AuthUser authenticatedUser;

        LoginDialog(UserDatabase database) {
            super((Frame) null, "Bootloader Finance | Entrar", true);
            this.database = database;
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setSize(480, 560);
            setResizable(false);
            setLocationRelativeTo(null);

            JPanel root = new JPanel(new BorderLayout());
            root.setBackground(new Color(246, 248, 247));
            root.add(createHeader(), BorderLayout.NORTH);
            cardPanel.setOpaque(false);
            cardPanel.setBorder(new EmptyBorder(24, 34, 30, 34));
            cardPanel.add(createLoginPanel(), "login");
            cardPanel.add(createRegisterPanel(), "register");
            root.add(cardPanel, BorderLayout.CENTER);
            setContentPane(root);
            cardLayout.show(cardPanel, "login");
        }

        AuthUser showDialog() {
            setVisible(true);
            return authenticatedUser;
        }

        private JPanel createHeader() {
            JPanel header = new JPanel();
            header.setBackground(LOGIN_NAVY);
            header.setBorder(new EmptyBorder(28, 34, 24, 34));
            header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
            JLabel brand = new JLabel("Bootloader Finance");
            brand.setForeground(Color.WHITE);
            brand.setFont(new Font("SansSerif", Font.BOLD, 24));
            JLabel subtitle = new JLabel("PLANEJAMENTO FINANCEIRO PESSOAL");
            subtitle.setForeground(new Color(145, 177, 161));
            subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
            header.add(brand);
            header.add(Box.createVerticalStrut(6));
            header.add(subtitle);
            return header;
        }

        private JPanel createLoginPanel() {
            JPanel panel = createFormPanel();
            panel.add(authTitle("Bem-vindo de volta", "Entre na sua conta para continuar."));
            panel.add(Box.createVerticalStrut(22));
            JTextField username = authTextField();
            JPasswordField password = authPasswordField();
            addAuthField(panel, "Usuário", username);
            addAuthField(panel, "Senha", password);
            panel.add(Box.createVerticalStrut(14));

            JButton login = authButton("Entrar");
            login.addActionListener(e -> {
                char[] enteredPassword = password.getPassword();
                try {
                    if (username.getText().trim().isEmpty() || enteredPassword.length == 0) {
                        showAuthMessage("Informe seu usuário e sua senha.");
                        return;
                    }
                    authenticatedUser = database.authenticate(username.getText(), enteredPassword);
                    if (authenticatedUser == null) {
                        showAuthMessage("Usuário ou senha incorretos.");
                        password.setText("");
                        return;
                    }
                    dispose();
                } catch (SQLException ex) {
                    showAuthError("Não foi possível entrar: " + ex.getMessage());
                } finally {
                    Arrays.fill(enteredPassword, '\0');
                }
            });
            panel.add(login);
            panel.add(Box.createVerticalStrut(14));
            panel.add(authLink("Não tem uma conta? Criar conta", "register"));
            return panel;
        }

        private JPanel createRegisterPanel() {
            JPanel panel = createFormPanel();
            panel.add(authTitle("Criar sua conta", "Seus dados ficam armazenados localmente."));
            panel.add(Box.createVerticalStrut(18));
            JTextField username = authTextField();
            JPasswordField password = authPasswordField();
            JPasswordField confirmPassword = authPasswordField();
            addAuthField(panel, "Usuário", username);
            addAuthField(panel, "Senha (mínimo 8 caracteres)", password);
            addAuthField(panel, "Confirme a senha", confirmPassword);
            panel.add(Box.createVerticalStrut(8));

            JButton register = authButton("Criar conta");
            register.addActionListener(e -> {
                String enteredUsername = username.getText().trim();
                char[] enteredPassword = password.getPassword();
                char[] confirmation = confirmPassword.getPassword();
                try {
                    if (!enteredUsername.matches("[A-Za-z0-9._-]{3,32}")) {
                        showAuthMessage("Use um usuário de 3 a 32 caracteres: letras, números, ponto, hífen ou sublinhado.");
                        return;
                    }
                    if (enteredPassword.length < 8) {
                        showAuthMessage("A senha deve ter pelo menos 8 caracteres.");
                        return;
                    }
                    if (!Arrays.equals(enteredPassword, confirmation)) {
                        showAuthMessage("As senhas não coincidem.");
                        return;
                    }
                    authenticatedUser = database.register(enteredUsername, enteredPassword);
                    dispose();
                } catch (SQLException ex) {
                    if (ex.getMessage() != null && ex.getMessage().contains("users.username")) {
                        showAuthMessage("Esse nome de usuário já está em uso.");
                    } else {
                        showAuthError("Não foi possível criar a conta: " + ex.getMessage());
                    }
                } finally {
                    Arrays.fill(enteredPassword, '\0');
                    Arrays.fill(confirmation, '\0');
                }
            });
            panel.add(register);
            panel.add(Box.createVerticalStrut(10));
            panel.add(authLink("Já tem uma conta? Entrar", "login"));
            return panel;
        }

        private JPanel createFormPanel() {
            JPanel panel = new JPanel();
            panel.setOpaque(false);
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            return panel;
        }

        private JLabel authTitle(String title, String subtitle) {
            JLabel label = new JLabel("<html><div style='text-align:center'>" +
                    "<span style='font-size:20pt;font-weight:bold'>" + title + "</span><br>" +
                    "<span style='font-size:10pt;color:#77857e'>" + subtitle + "</span></div></html>");
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
            label.setForeground(new Color(35, 48, 43));
            return label;
        }

        private void addAuthField(JPanel panel, String labelText, JComponent field) {
            JLabel label = new JLabel(labelText);
            label.setForeground(new Color(74, 91, 82));
            label.setFont(new Font("SansSerif", Font.BOLD, 11));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            field.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(label);
            panel.add(Box.createVerticalStrut(5));
            panel.add(field);
            panel.add(Box.createVerticalStrut(12));
        }

        private JTextField authTextField() {
            JTextField field = new JTextField();
            styleAuthField(field);
            return field;
        }

        private JPasswordField authPasswordField() {
            JPasswordField field = new JPasswordField();
            styleAuthField(field);
            return field;
        }

        private void styleAuthField(JTextField field) {
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            field.setPreferredSize(new Dimension(340, 38));
            field.setFont(new Font("SansSerif", Font.PLAIN, 13));
            field.setBackground(Color.WHITE);
            field.setBorder(new CompoundBorder(new LineBorder(new Color(222, 231, 226)),
                    new EmptyBorder(8, 10, 8, 10)));
        }

        private JButton authButton(String text) {
            JButton button = new JButton(text);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            button.setPreferredSize(new Dimension(340, 42));
            button.setForeground(LOGIN_GREEN);
            button.setBackground(new Color(229, 245, 237));
            button.setFont(new Font("SansSerif", Font.BOLD, 13));
            button.setFocusPainted(false);
            button.setBorder(new EmptyBorder(10, 15, 10, 15));
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return button;
        }

        private JButton authLink(String text, String card) {
            JButton button = new JButton(text);
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setForeground(LOGIN_GREEN);
            button.setBackground(new Color(246, 248, 247));
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.addActionListener(e -> cardLayout.show(cardPanel, card));
            return button;
        }

        private void showAuthMessage(String message) {
            JOptionPane.showMessageDialog(this, message, "Atenção", JOptionPane.WARNING_MESSAGE);
        }

        private void showAuthError(String message) {
            JOptionPane.showMessageDialog(this, message, "Erro de autenticação", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class Simulation {
        LocalDateTime date;
        String scenario;
        double initial, monthly, rate, inflation, invested, balance, interest, realBalance, totalReturn;
        int months;
        List<Double> balances, investments;

        Simulation(LocalDateTime date, String scenario, double initial, double monthly, double rate,
                   double inflation, int months, double invested, double balance, double interest,
                   double realBalance, double totalReturn, List<Double> balances, List<Double> investments) {
            this.date = date; this.scenario = scenario; this.initial = initial; this.monthly = monthly;
            this.rate = rate; this.inflation = inflation; this.months = months; this.invested = invested;
            this.balance = balance; this.interest = interest; this.realBalance = realBalance;
            this.totalReturn = totalReturn; this.balances = balances; this.investments = investments;
        }
    }

    private static class InventoryProduct {
        final long id;
        final String name;
        final String category;
        final int quantity;
        final int minimumQuantity;
        final double unitPrice;

        InventoryProduct(long id, String name, String category, int quantity, int minimumQuantity, double unitPrice) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.quantity = quantity;
            this.minimumQuantity = minimumQuantity;
            this.unitPrice = unitPrice;
        }
    }

    private static class InventoryDatabase {
        private static final String URL = "jdbc:sqlite:bootloader-finance.db";
        private SQLException initializationError;

        InventoryDatabase() {
            try (Connection connection = DriverManager.getConnection(URL);
                 Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS inventory_products (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, owner_user_id INTEGER NOT NULL, " +
                        "name TEXT NOT NULL, category TEXT NOT NULL, quantity INTEGER NOT NULL, " +
                        "minimum_quantity INTEGER NOT NULL, unit_price REAL NOT NULL)");
                statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_inventory_owner " +
                        "ON inventory_products(owner_user_id)");
            } catch (SQLException ex) {
                initializationError = ex;
            }
        }

        private Connection connect() throws SQLException {
            if (initializationError != null) {
                throw initializationError;
            }
            return DriverManager.getConnection(URL);
        }

        void insert(InventoryProduct product, long userId) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "INSERT INTO inventory_products " +
                         "(owner_user_id, name, category, quantity, minimum_quantity, unit_price) " +
                         "VALUES (?, ?, ?, ?, ?, ?)")) {
                statement.setLong(1, userId);
                statement.setString(2, product.name);
                statement.setString(3, product.category);
                statement.setInt(4, product.quantity);
                statement.setInt(5, product.minimumQuantity);
                statement.setDouble(6, product.unitPrice);
                statement.executeUpdate();
            }
        }

        void update(InventoryProduct product, long userId) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "UPDATE inventory_products SET name = ?, category = ?, quantity = ?, " +
                         "minimum_quantity = ?, unit_price = ? WHERE id = ? AND owner_user_id = ?")) {
                statement.setString(1, product.name);
                statement.setString(2, product.category);
                statement.setInt(3, product.quantity);
                statement.setInt(4, product.minimumQuantity);
                statement.setDouble(5, product.unitPrice);
                statement.setLong(6, product.id);
                statement.setLong(7, userId);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("O produto não existe ou não pertence a esta conta.");
                }
            }
        }

        boolean adjustQuantity(long productId, long userId, int change) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "UPDATE inventory_products SET quantity = quantity + ? " +
                         "WHERE id = ? AND owner_user_id = ? AND quantity + ? BETWEEN 0 AND 1000000000")) {
                statement.setInt(1, change);
                statement.setLong(2, productId);
                statement.setLong(3, userId);
                statement.setInt(4, change);
                if (statement.executeUpdate() == 1) {
                    return true;
                }
            }
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT 1 FROM inventory_products WHERE id = ? AND owner_user_id = ?")) {
                statement.setLong(1, productId);
                statement.setLong(2, userId);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("O produto não existe ou não pertence a esta conta.");
                    }
                }
            }
            return false;
        }

        void delete(long productId, long userId) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "DELETE FROM inventory_products WHERE id = ? AND owner_user_id = ?")) {
                statement.setLong(1, productId);
                statement.setLong(2, userId);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("O produto não existe ou não pertence a esta conta.");
                }
            }
        }

        List<InventoryProduct> findAll(long userId) throws SQLException {
            List<InventoryProduct> products = new ArrayList<>();
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT id, name, category, quantity, minimum_quantity, unit_price " +
                         "FROM inventory_products WHERE owner_user_id = ? ORDER BY name COLLATE NOCASE, id")) {
                statement.setLong(1, userId);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        products.add(new InventoryProduct(rows.getLong("id"), rows.getString("name"),
                                rows.getString("category"), rows.getInt("quantity"),
                                rows.getInt("minimum_quantity"), rows.getDouble("unit_price")));
                    }
                }
            }
            return products;
        }
    }

    private static class StoreHours {
        final int dayOfWeek;
        final boolean open;
        final LocalTime openingTime;
        final LocalTime closingTime;

        StoreHours(int dayOfWeek, boolean open, LocalTime openingTime, LocalTime closingTime) {
            this.dayOfWeek = dayOfWeek;
            this.open = open;
            this.openingTime = openingTime;
            this.closingTime = closingTime;
        }
    }

    private static class TimePunch {
        final String employeeName;
        final LocalDateTime entryTime;
        final LocalDateTime exitTime;

        TimePunch(String employeeName, LocalDateTime entryTime, LocalDateTime exitTime) {
            this.employeeName = employeeName;
            this.entryTime = entryTime;
            this.exitTime = exitTime;
        }
    }

    private static class StoreOperationsDatabase {
        private static final String URL = "jdbc:sqlite:bootloader-finance.db";
        private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
        private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        private SQLException initializationError;

        StoreOperationsDatabase() {
            try (Connection connection = DriverManager.getConnection(URL);
                 Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS store_hours (" +
                        "owner_user_id INTEGER NOT NULL, day_of_week INTEGER NOT NULL CHECK(day_of_week BETWEEN 1 AND 7), " +
                        "is_open INTEGER NOT NULL CHECK(is_open IN (0, 1)), opening_time TEXT NOT NULL, " +
                        "closing_time TEXT NOT NULL, PRIMARY KEY(owner_user_id, day_of_week))");
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS employee_time_punches (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, owner_user_id INTEGER NOT NULL, " +
                        "employee_name TEXT NOT NULL, entry_time TEXT NOT NULL, exit_time TEXT)");
                statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_time_punches_owner_entry " +
                        "ON employee_time_punches(owner_user_id, entry_time)");
                statement.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS idx_time_punches_open_employee " +
                        "ON employee_time_punches(owner_user_id, lower(employee_name)) WHERE exit_time IS NULL");
            } catch (SQLException ex) {
                initializationError = ex;
            }
        }

        private Connection connect() throws SQLException {
            if (initializationError != null) {
                throw initializationError;
            }
            return DriverManager.getConnection(URL);
        }

        void ensureDefaultHours(long userId) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "INSERT OR IGNORE INTO store_hours " +
                         "(owner_user_id, day_of_week, is_open, opening_time, closing_time) VALUES (?, ?, ?, ?, ?)")) {
                for (int day = 1; day <= 7; day++) {
                    boolean open = day <= 6;
                    LocalTime opening = LocalTime.of(9, 0);
                    LocalTime closing = day == 6 ? LocalTime.of(13, 0) : LocalTime.of(18, 0);
                    statement.setLong(1, userId);
                    statement.setInt(2, day);
                    statement.setInt(3, open ? 1 : 0);
                    statement.setString(4, opening.format(TIME_FORMAT));
                    statement.setString(5, closing.format(TIME_FORMAT));
                    statement.addBatch();
                }
                statement.executeBatch();
            }
        }

        List<StoreHours> findHours(long userId) throws SQLException {
            List<StoreHours> hours = new ArrayList<>();
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT day_of_week, is_open, opening_time, closing_time FROM store_hours " +
                         "WHERE owner_user_id = ? ORDER BY day_of_week")) {
                statement.setLong(1, userId);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        hours.add(new StoreHours(rows.getInt("day_of_week"), rows.getInt("is_open") == 1,
                                LocalTime.parse(rows.getString("opening_time")),
                                LocalTime.parse(rows.getString("closing_time"))));
                    }
                }
            }
            return hours;
        }

        void saveHours(long userId, int day, boolean open, LocalTime opening, LocalTime closing) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "UPDATE store_hours SET is_open = ?, opening_time = ?, closing_time = ? " +
                         "WHERE owner_user_id = ? AND day_of_week = ?")) {
                statement.setInt(1, open ? 1 : 0);
                statement.setString(2, opening.format(TIME_FORMAT));
                statement.setString(3, closing.format(TIME_FORMAT));
                statement.setLong(4, userId);
                statement.setInt(5, day);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("O horário do dia selecionado não foi encontrado.");
                }
            }
        }

        boolean clockIn(long userId, String employeeName, LocalDateTime entryTime) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "INSERT INTO employee_time_punches (owner_user_id, employee_name, entry_time) " +
                         "VALUES (?, ?, ?)")) {
                statement.setLong(1, userId);
                statement.setString(2, employeeName);
                statement.setString(3, entryTime.format(DATE_TIME_FORMAT));
                statement.executeUpdate();
                return true;
            } catch (SQLException ex) {
                if (ex.getMessage() != null && ex.getMessage().contains("idx_time_punches_open_employee")) {
                    return false;
                }
                throw ex;
            }
        }

        boolean clockOut(long userId, String employeeName, LocalDateTime exitTime) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "UPDATE employee_time_punches SET exit_time = ? WHERE id = (" +
                         "SELECT id FROM employee_time_punches WHERE owner_user_id = ? " +
                         "AND employee_name = ? COLLATE NOCASE AND exit_time IS NULL " +
                         "ORDER BY entry_time DESC, id DESC LIMIT 1)")) {
                statement.setString(1, exitTime.format(DATE_TIME_FORMAT));
                statement.setLong(2, userId);
                statement.setString(3, employeeName);
                return statement.executeUpdate() == 1;
            }
        }

        List<TimePunch> findTimePunches(long userId) throws SQLException {
            List<TimePunch> punches = new ArrayList<>();
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT employee_name, entry_time, exit_time FROM employee_time_punches " +
                         "WHERE owner_user_id = ? ORDER BY entry_time DESC, id DESC LIMIT 200")) {
                statement.setLong(1, userId);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        String exitTime = rows.getString("exit_time");
                        punches.add(new TimePunch(rows.getString("employee_name"),
                                LocalDateTime.parse(rows.getString("entry_time"), DATE_TIME_FORMAT),
                                exitTime == null ? null : LocalDateTime.parse(exitTime, DATE_TIME_FORMAT)));
                    }
                }
            }
            return punches;
        }
    }

    private static class SimulationDatabase {
        private static final String URL = "jdbc:sqlite:bootloader-finance.db";
        private SQLException initializationError;

        SimulationDatabase() {
            try (Connection connection = connectUnchecked()) {
                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate("CREATE TABLE IF NOT EXISTS simulations (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "owner_user_id INTEGER, " +
                            "date TEXT NOT NULL, scenario TEXT NOT NULL, initial_value REAL NOT NULL, " +
                            "monthly_value REAL NOT NULL, rate REAL NOT NULL, inflation REAL NOT NULL, " +
                            "months INTEGER NOT NULL, invested REAL NOT NULL, balance REAL NOT NULL, " +
                            "interest REAL NOT NULL, real_balance REAL NOT NULL, total_return REAL NOT NULL)");
                    boolean hasOwnerColumn = false;
                    try (ResultSet columns = statement.executeQuery("PRAGMA table_info(simulations)")) {
                        while (columns.next()) {
                            if ("owner_user_id".equals(columns.getString("name"))) {
                                hasOwnerColumn = true;
                                break;
                            }
                        }
                    }
                    if (!hasOwnerColumn) {
                        statement.executeUpdate("ALTER TABLE simulations ADD COLUMN owner_user_id INTEGER");
                    }
                    statement.executeUpdate("CREATE TABLE IF NOT EXISTS projection_points (" +
                            "simulation_id INTEGER NOT NULL, month INTEGER NOT NULL, " +
                            "invested REAL NOT NULL, balance REAL NOT NULL, " +
                            "FOREIGN KEY(simulation_id) REFERENCES simulations(id) ON DELETE CASCADE)");
                    statement.executeUpdate("PRAGMA foreign_keys = ON");
                    statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_projection_simulation " +
                            "ON projection_points(simulation_id)");
                    statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_simulations_owner " +
                            "ON simulations(owner_user_id)");
                }
            } catch (SQLException ex) {
                initializationError = ex;
            }
        }

        private Connection connectUnchecked() throws SQLException {
            if (initializationError != null) {
                throw initializationError;
            }
            return DriverManager.getConnection(URL);
        }

        private Connection connect() throws SQLException {
            if (initializationError != null) {
                throw initializationError;
            }
            return DriverManager.getConnection(URL);
        }

        void insert(Simulation simulation, long userId) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "INSERT INTO simulations (owner_user_id, date, scenario, initial_value, monthly_value, rate, inflation, " +
                         "months, invested, balance, interest, real_balance, total_return) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                         Statement.RETURN_GENERATED_KEYS)) {
                connection.setAutoCommit(false);
                statement.setLong(1, userId);
                statement.setString(2, simulation.date.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                statement.setString(3, simulation.scenario);
                statement.setDouble(4, simulation.initial);
                statement.setDouble(5, simulation.monthly);
                statement.setDouble(6, simulation.rate);
                statement.setDouble(7, simulation.inflation);
                statement.setInt(8, simulation.months);
                statement.setDouble(9, simulation.invested);
                statement.setDouble(10, simulation.balance);
                statement.setDouble(11, simulation.interest);
                statement.setDouble(12, simulation.realBalance);
                statement.setDouble(13, simulation.totalReturn);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Não foi possível obter o identificador da simulação.");
                    }
                    long simulationId = keys.getLong(1);
                    try (PreparedStatement pointStatement = connection.prepareStatement(
                            "INSERT INTO projection_points (simulation_id, month, invested, balance) " +
                            "VALUES (?, ?, ?, ?)")) {
                        for (int month = 0; month < simulation.balances.size(); month++) {
                            pointStatement.setLong(1, simulationId);
                            pointStatement.setInt(2, month);
                            pointStatement.setDouble(3, simulation.investments.get(month));
                            pointStatement.setDouble(4, simulation.balances.get(month));
                            pointStatement.addBatch();
                        }
                        pointStatement.executeBatch();
                    }
                }
                connection.commit();
            } catch (SQLException ex) {
                throw ex;
            }
        }

        List<Simulation> findAll(long userId) throws SQLException {
            List<Simulation> simulations = new ArrayList<>();
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT * FROM simulations WHERE owner_user_id = ? ORDER BY date DESC, id DESC")) {
                statement.setLong(1, userId);
                try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    long id = rows.getLong("id");
                    List<Double> balances = new ArrayList<>();
                    List<Double> investments = new ArrayList<>();
                    try (PreparedStatement pointsStatement = connection.prepareStatement(
                            "SELECT month, invested, balance FROM projection_points " +
                            "WHERE simulation_id = ? ORDER BY month");
                         ) {
                        pointsStatement.setLong(1, id);
                        try (ResultSet points = pointsStatement.executeQuery()) {
                            while (points.next()) {
                                investments.add(points.getDouble("invested"));
                                balances.add(points.getDouble("balance"));
                            }
                        }
                    }
                    if (balances.isEmpty()) {
                        balances = new ArrayList<>();
                        investments = new ArrayList<>();
                        balances.add(rows.getDouble("balance"));
                        investments.add(rows.getDouble("invested"));
                    }
                    simulations.add(new Simulation(
                            LocalDateTime.parse(rows.getString("date"), DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                            rows.getString("scenario"),
                            rows.getDouble("initial_value"),
                            rows.getDouble("monthly_value"),
                            rows.getDouble("rate"),
                            rows.getDouble("inflation"),
                            rows.getInt("months"),
                            rows.getDouble("invested"),
                            rows.getDouble("balance"),
                            rows.getDouble("interest"),
                            rows.getDouble("real_balance"),
                            rows.getDouble("total_return"),
                            balances,
                            investments));
                }
                }
            }
            return simulations;
        }

        void clear(long userId) throws SQLException {
            try (Connection connection = connect();
                 PreparedStatement points = connection.prepareStatement(
                         "DELETE FROM projection_points WHERE simulation_id IN " +
                         "(SELECT id FROM simulations WHERE owner_user_id = ?)");
                 PreparedStatement simulations = connection.prepareStatement(
                         "DELETE FROM simulations WHERE owner_user_id = ?")) {
                connection.setAutoCommit(false);
                points.setLong(1, userId);
                points.executeUpdate();
                simulations.setLong(1, userId);
                simulations.executeUpdate();
                connection.commit();
            }
        }
    }

    private static class ProjectionChart extends JPanel {
        private List<Double> balances = new ArrayList<>();
        private List<Double> investments = new ArrayList<>();

        ProjectionChart() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(450, 270));
        }

        void setData(List<Double> balances, List<Double> investments) {
            this.balances = new ArrayList<>(balances);
            this.investments = new ArrayList<>(investments);
            repaint();
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int left = 48, right = 18, top = 20, bottom = 35;
            int w = getWidth() - left - right, h = getHeight() - top - bottom;
            g.setColor(new Color(235, 240, 237));
            for (int i = 0; i <= 4; i++) {
                int y = top + i * h / 4;
                g.drawLine(left, y, left + w, y);
            }
            if (balances.size() < 2) {
                g.setColor(new Color(130, 145, 137));
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g.drawString("Realize uma simulação para visualizar a projeção.", left + 10, top + h / 2);
                g.dispose();
                return;
            }
            double max = balances.stream().mapToDouble(Double::doubleValue).max().orElse(1);
            max = Math.max(max, 1);
            drawLine(g, investments, left, top, w, h, max, new Color(153, 169, 160), false);
            drawLine(g, balances, left, top, w, h, max, new Color(20, 125, 82), true);
            g.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g.setColor(new Color(119, 133, 126));
            g.drawString("Mês 0", left, top + h + 20);
            g.drawString("Mês " + (balances.size() - 1), left + w - 45, top + h + 20);
            g.setColor(new Color(20, 125, 82)); g.drawLine(left + 5, 10, left + 22, 10); g.drawString("Saldo projetado", left + 27, 13);
            g.setColor(new Color(153, 169, 160)); g.drawLine(left + 140, 10, left + 157, 10); g.drawString("Total investido", left + 162, 13);
            g.dispose();
        }

        private void drawLine(Graphics2D g, List<Double> values, int left, int top, int w, int h,
                              double max, Color color, boolean thicker) {
            g.setColor(color);
            g.setStroke(new BasicStroke(thicker ? 2.5f : 1.8f));
            int n = values.size();
            for (int i = 1; i < n; i++) {
                int x1 = left + (i - 1) * w / (n - 1);
                int x2 = left + i * w / (n - 1);
                int y1 = top + h - (int)(values.get(i - 1) / max * h);
                int y2 = top + h - (int)(values.get(i) / max * h);
                g.drawLine(x1, y1, x2, y2);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            try {
                UserDatabase userDatabase = new UserDatabase();
                showLogin(userDatabase);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null,
                        "Não foi possível abrir o banco de dados de usuários.\n" + ex.getMessage(),
                        "Erro de inicialização", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void showLogin(UserDatabase userDatabase) {
        AuthUser user = new LoginDialog(userDatabase).showDialog();
        if (user != null) {
            new BootloaderFinance(user, userDatabase).setVisible(true);
        }
    }
}
