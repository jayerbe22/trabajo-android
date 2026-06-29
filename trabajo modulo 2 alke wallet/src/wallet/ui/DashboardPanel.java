package wallet.ui;

import wallet.model.Account;
import wallet.model.Currency;
import wallet.model.Transaction;
import wallet.service.WalletService;
import wallet.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final WalletService service;
    private final Runnable onLogout;

    // Balance display
    private JLabel balanceLabel;
    private JLabel currencyLabel;
    private JLabel ownerLabel;
    private JLabel idLabel;

    // Currency selector
    private JComboBox<Currency> currencyCombo;

    // Operation fields
    private JComboBox<Currency> opCurrencyCombo;
    private JTextField amountField;
    private JTextField noteField;

    // History table
    private DefaultTableModel tableModel;

    public DashboardPanel(WalletService service, Runnable onLogout) {
        this.service = service;
        this.onLogout = onLogout;
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_DARK);
        buildUI();
    }

    // ── Build UI ──────────────────────────────────────────────────────────────

    private void buildUI() {
        add(buildTopBar(),   BorderLayout.NORTH);
        add(buildCenter(),   BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                new EmptyBorder(10, 20, 10, 20)));

        JLabel title = UITheme.label("💳 WalletApp", UITheme.FONT_HEAD, UITheme.ACCENT);
        ownerLabel   = UITheme.label("", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
        idLabel      = UITheme.label("", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setBackground(UITheme.BG_CARD);
        left.add(title); left.add(ownerLabel); left.add(idLabel);

        JButton logoutBtn = UITheme.button("Cerrar sesión", UITheme.ACCENT_RED);
        logoutBtn.setFont(UITheme.FONT_SMALL);
        logoutBtn.addActionListener(e -> { service.logout(); onLogout.run(); });

        bar.add(left,      BorderLayout.WEST);
        bar.add(logoutBtn, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setBackground(UITheme.BG_DARK);
        center.setBorder(new EmptyBorder(20, 24, 20, 24));

        center.add(buildBalanceCard(),    BorderLayout.NORTH);
        center.add(buildOperationsPanel(), BorderLayout.CENTER);
        return center;
    }

    // ── Balance card ──────────────────────────────────────────────────────────

    private JPanel buildBalanceCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 8));

        JLabel lbl = UITheme.label("SALDO DISPONIBLE", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        balanceLabel  = UITheme.label("$0", UITheme.FONT_MONO, UITheme.ACCENT);
        currencyLabel = UITheme.label("CLP", UITheme.FONT_BODY, UITheme.TEXT_MUTED);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.BG_CARD);
        top.add(lbl, BorderLayout.WEST);

        // Currency switcher
        currencyCombo = new JComboBox<>(Currency.values());
        currencyCombo.setFont(UITheme.FONT_SMALL);
        currencyCombo.setBackground(UITheme.BG_FIELD);
        currencyCombo.setForeground(UITheme.TEXT_PRIMARY);
        currencyCombo.setPreferredSize(new Dimension(220, 28));
        currencyCombo.addActionListener(e -> {
            Currency sel = (Currency) currencyCombo.getSelectedItem();
            if (sel != null && service.getCurrentAccount() != null) {
                service.switchDisplayCurrency(sel);
                refreshAll();
            }
        });

        JPanel switchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        switchPanel.setBackground(UITheme.BG_CARD);
        switchPanel.add(UITheme.label("Ver en:", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        switchPanel.add(currencyCombo);

        top.add(switchPanel, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel amtPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        amtPanel.setBackground(UITheme.BG_CARD);
        amtPanel.add(balanceLabel);
        amtPanel.add(currencyLabel);
        card.add(amtPanel, BorderLayout.CENTER);

        return card;
    }

    // ── Operations panel ──────────────────────────────────────────────────────

    private JSplitPane buildOperationsPanel() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildFormCard(), buildHistoryCard());
        split.setBackground(UITheme.BG_DARK);
        split.setBorder(null);
        split.setDividerSize(8);
        split.setResizeWeight(0.35);
        return split;
    }

    private JPanel buildFormCard() {
        JPanel card = UITheme.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 6, 0);
        g.gridx = 0; g.weightx = 1;

        // Title
        g.gridy = 0;
        card.add(UITheme.label("Operaciones", UITheme.FONT_HEAD, UITheme.TEXT_PRIMARY), g);

        // Amount
        g.gridy = 1;
        card.add(UITheme.label("Monto", UITheme.FONT_SMALL, UITheme.TEXT_MUTED), g);
        g.gridy = 2;
        amountField = UITheme.field(16);
        amountField.setToolTipText("Ej: 10000");
        card.add(amountField, g);

        // Op currency
        g.gridy = 3;
        card.add(UITheme.label("Moneda de la operación", UITheme.FONT_SMALL, UITheme.TEXT_MUTED), g);
        g.gridy = 4;
        opCurrencyCombo = new JComboBox<>(Currency.values());
        opCurrencyCombo.setBackground(UITheme.BG_FIELD);
        opCurrencyCombo.setForeground(UITheme.TEXT_PRIMARY);
        opCurrencyCombo.setFont(UITheme.FONT_BODY);
        card.add(opCurrencyCombo, g);

        // Note
        g.gridy = 5;
        card.add(UITheme.label("Nota (opcional)", UITheme.FONT_SMALL, UITheme.TEXT_MUTED), g);
        g.gridy = 6;
        noteField = UITheme.field(16);
        card.add(noteField, g);

        // Buttons
        g.gridy = 7; g.insets = new Insets(16, 0, 4, 0);
        JButton depBtn = UITheme.button("⬆  Ingresar", UITheme.ACCENT_GREEN);
        depBtn.addActionListener(e -> doDeposit());
        card.add(depBtn, g);

        g.gridy = 8; g.insets = new Insets(4, 0, 4, 0);
        JButton witBtn = UITheme.button("⬇  Retirar", UITheme.ACCENT_RED);
        witBtn.addActionListener(e -> doWithdraw());
        card.add(witBtn, g);

        // Filler
        g.gridy = 9; g.weighty = 1;
        card.add(Box.createVerticalGlue(), g);

        return card;
    }

    private JPanel buildHistoryCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));

        JLabel title = UITheme.label("Historial de movimientos", UITheme.FONT_HEAD, UITheme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        String[] cols = {"Fecha", "Tipo", "Monto", "Moneda", "Nota", "Saldo (CLP)"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(UITheme.FONT_SMALL);
        table.setFont(UITheme.FONT_SMALL);
        table.setFillsViewportHeight(true);

        // Color rows by type
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                setBackground(row % 2 == 0 ? UITheme.BG_CARD : UITheme.BG_FIELD);
                setForeground(UITheme.TEXT_PRIMARY);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                String type = (String) tbl.getModel().getValueAt(row, 1);
                if (!sel) {
                    if ("Ingreso".equals(type))    setForeground(UITheme.ACCENT_GREEN);
                    else if ("Retiro".equals(type)) setForeground(UITheme.ACCENT_RED);
                    else if (col != 1)              setForeground(UITheme.TEXT_PRIMARY);
                }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        scroll.setBackground(UITheme.BG_DARK);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void doDeposit() {
        double amount = parseAmount(); if (amount < 0) return;
        Currency cur = (Currency) opCurrencyCombo.getSelectedItem();
        boolean ok = service.deposit(amount, cur, noteField.getText().trim());
        if (ok) { refreshAll(); noteField.setText(""); amountField.setText(""); }
        else show("Monto inválido.", false);
    }

    private void doWithdraw() {
        double amount = parseAmount(); if (amount < 0) return;
        Currency cur = (Currency) opCurrencyCombo.getSelectedItem();
        boolean ok = service.withdraw(amount, cur, noteField.getText().trim());
        if (ok) { refreshAll(); noteField.setText(""); amountField.setText(""); }
        else show("Saldo insuficiente o monto inválido.", false);
    }

    private double parseAmount() {
        try {
            double v = Double.parseDouble(amountField.getText().trim().replace(",", "."));
            if (v <= 0) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            show("Ingresa un monto numérico válido mayor a 0.", false);
            return -1;
        }
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    public void refreshAll() {
        Account acc = service.getCurrentAccount();
        if (acc == null) return;

        ownerLabel.setText(acc.getOwner());
        idLabel.setText("  ID: " + acc.getId());

        // Balance
        Currency disp = acc.getDisplayCurrency();
        double displayBal = acc.getDisplayBalance();
        String formatted;
        if (disp == Currency.BTC) {
            formatted = String.format("%.8f", displayBal);
        } else {
            formatted = String.format("%,.2f", displayBal);
        }
        balanceLabel.setText(formatted);
        currencyLabel.setText(disp.getCode());

        // Sync combo without firing listener
        currencyCombo.removeAllItems();
        for (Currency c : Currency.values()) currencyCombo.addItem(c);
        currencyCombo.setSelectedItem(disp);

        // History
        tableModel.setRowCount(0);
        List<Transaction> txs = acc.getTransactions();
        for (int i = txs.size() - 1; i >= 0; i--) {
            Transaction tx = txs.get(i);
            String amt;
            if (tx.getCurrency() == Currency.BTC)
                amt = String.format("%.8f", tx.getAmount());
            else
                amt = String.format("%,.2f", tx.getAmount());

            tableModel.addRow(new Object[]{
                    tx.getFormattedTimestamp(),
                    tx.getTypeLabel(),
                    amt,
                    tx.getCurrency().getCode(),
                    tx.getDescription(),
                    String.format("%,.0f", tx.getBalanceAfter())
            });
        }
    }

    private void show(String msg, boolean ok) {
        JOptionPane.showMessageDialog(this, msg,
                ok ? "Éxito" : "Error",
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}
