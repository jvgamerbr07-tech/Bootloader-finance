package br.com.bootloader;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDateTime;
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

    private JTextField initialField, monthlyField, rateField, monthsField, inflationField;
    private JComboBox<String> scenarioBox;
    private JLabel resultBalance, resultInvested, resultInterest, resultReturn;
    private JLabel dashboardBalance, dashboardGrowth, dashboardMonths, dashboardInterest;
    private ProjectionChart projectionChart, dashboardChart;
    private DefaultTableModel historyModel;

    public BootloaderFinance() {
        super("Bootloader Finance | Simulador financeiro");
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
        content.add(createHistory(), "history");
        content.add(createSettings(), "settings");
        add(content, BorderLayout.CENTER);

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
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setForeground(MUTED);
        t.setFont(new Font("SansSerif", Font.BOLD, 9));
        value.setForeground(TEXT);
        value.setFont(new Font("SansSerif", Font.BOLD, 21));
        JLabel h = new JLabel(hint);
        h.setForeground(MUTED);
        h.setFont(new Font("SansSerif", Font.PLAIN, 10));
        card.add(t);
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
        card.add(sectionTitle("Simulações salvas", "Os dados ficam disponíveis enquanto o aplicativo estiver aberto."), BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton clear = secondaryButton("Limpar histórico");
        clear.addActionListener(e -> {
            history.clear();
            historyModel.setRowCount(0);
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
        addInfo(card, "Limitação", "As projeções são estimativas e não representam garantia de rentabilidade.");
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
        history.add(lastSimulation);
        historyModel.addRow(new Object[]{
                lastSimulation.date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                lastSimulation.scenario,
                currency.format(lastSimulation.invested),
                currency.format(lastSimulation.balance),
                currency.format(lastSimulation.interest)
        });
        JOptionPane.showMessageDialog(this, "Simulação salva no histórico.");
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
            new BootloaderFinance().setVisible(true);
        });
    }
}
