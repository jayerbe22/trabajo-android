package wallet.ui;

import wallet.model.Account;
import wallet.service.WalletService;
import wallet.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AuthPanel extends JPanel {

    private final WalletService service;
    private final Runnable onLoginSuccess;

    // Login fields
    private final JTextField loginEmail    = UITheme.field(22);
    private final JPasswordField loginPin  = UITheme.passField(22);

    // Register fields
    private final JTextField regName   = UITheme.field(22);
    private final JTextField regEmail  = UITheme.field(22);
    private final JPasswordField regPin= UITheme.passField(22);
    private final JPasswordField regPin2= UITheme.passField(22);
    private final JTextField regAmount = UITheme.field(22);

    public AuthPanel(WalletService service, Runnable onLoginSuccess) {
        this.service = service;
        this.onLoginSuccess = onLoginSuccess;
        setLayout(new GridBagLayout());
        setBackground(UITheme.BG_DARK);
        buildUI();
    }

    private void buildUI() {
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(UITheme.BG_DARK);
        center.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Header
        JLabel logo = UITheme.label("💳 WalletApp", UITheme.FONT_TITLE, UITheme.ACCENT);
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = UITheme.label("Tu billetera digital segura", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(UITheme.BG_DARK);
        header.add(logo); header.add(sub);
        center.add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UITheme.BG_CARD);
        tabs.setForeground(UITheme.TEXT_PRIMARY);
        tabs.setFont(UITheme.FONT_BODY);
        tabs.addTab("Iniciar sesión", buildLoginTab());
        tabs.addTab("Crear cuenta",   buildRegisterTab());
        center.add(tabs, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        add(center, gbc);
    }

    private JPanel buildLoginTab() {
        JPanel p = UITheme.card();
        p.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill   = GridBagConstraints.HORIZONTAL;

        addRow(p, g, 0, "Correo electrónico", loginEmail);
        addRow(p, g, 1, "PIN (4 dígitos)", loginPin);

        JButton btn = UITheme.button("Entrar", UITheme.ACCENT);
        btn.addActionListener(e -> doLogin());
        g.gridy = 2; g.gridx = 0; g.gridwidth = 2;
        g.insets = new Insets(14, 4, 4, 4);
        p.add(btn, g);
        return p;
    }

    private JPanel buildRegisterTab() {
        JPanel p = UITheme.card();
        p.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill   = GridBagConstraints.HORIZONTAL;

        addRow(p, g, 0, "Nombre completo", regName);
        addRow(p, g, 1, "Correo electrónico", regEmail);
        addRow(p, g, 2, "PIN (4 dígitos)", regPin);
        addRow(p, g, 3, "Confirmar PIN", regPin2);
        addRow(p, g, 4, "Saldo inicial (CLP)", regAmount);

        JButton btn = UITheme.button("Crear cuenta", UITheme.ACCENT_GREEN);
        btn.addActionListener(e -> doRegister());
        g.gridy = 5; g.gridx = 0; g.gridwidth = 2;
        g.insets = new Insets(14, 4, 4, 4);
        p.add(btn, g);
        return p;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String labelText, JComponent field) {
        g.gridy = row; g.gridwidth = 1;
        g.gridx = 0; g.weightx = 0;
        p.add(UITheme.label(labelText, UITheme.FONT_BODY, UITheme.TEXT_MUTED), g);
        g.gridx = 1; g.weightx = 1;
        p.add(field, g);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void doLogin() {
        String email = loginEmail.getText().trim();
        String pin   = new String(loginPin.getPassword());
        if (email.isEmpty() || pin.isEmpty()) {
            show("Por favor completa todos los campos.", false); return;
        }
        Account acc = service.login(email, pin);
        if (acc == null) {
            show("Correo o PIN incorrecto.", false);
        } else {
            onLoginSuccess.run();
        }
    }

    private void doRegister() {
        String name   = regName.getText().trim();
        String email  = regEmail.getText().trim();
        String pin    = new String(regPin.getPassword());
        String pin2   = new String(regPin2.getPassword());
        String amtStr = regAmount.getText().trim();

        if (name.isEmpty() || email.isEmpty() || pin.isEmpty() || amtStr.isEmpty()) {
            show("Completa todos los campos.", false); return;
        }
        if (!pin.matches("\\d{4}")) {
            show("El PIN debe tener exactamente 4 dígitos.", false); return;
        }
        if (!pin.equals(pin2)) {
            show("Los PINs no coinciden.", false); return;
        }
        double amount;
        try { amount = Double.parseDouble(amtStr); } catch (NumberFormatException ex) {
            show("Saldo inicial inválido.", false); return;
        }
        if (amount < 0) { show("El saldo inicial no puede ser negativo.", false); return; }

        Account acc = service.register(name, email, pin, amount);
        if (acc == null) {
            show("Ese correo ya está registrado.", false);
        } else {
            show("¡Cuenta creada! Ya puedes iniciar sesión.", true);
            clearRegister();
        }
    }

    private void show(String msg, boolean ok) {
        JOptionPane.showMessageDialog(this, msg,
                ok ? "Éxito" : "Error",
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void clearRegister() {
        regName.setText(""); regEmail.setText("");
        regPin.setText(""); regPin2.setText(""); regAmount.setText("");
    }
}
