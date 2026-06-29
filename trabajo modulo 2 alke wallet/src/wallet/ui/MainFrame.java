package wallet.ui;

import wallet.service.WalletService;
import wallet.util.UITheme;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final WalletService service = new WalletService();
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private DashboardPanel dashboardPanel;

    public MainFrame() {
        super("WalletApp — Billetera Digital");
        UITheme.applyGlobalDefaults();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setPreferredSize(new Dimension(1050, 680));
        setBackground(UITheme.BG_DARK);
        buildCards();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildCards() {
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setBackground(UITheme.BG_DARK);

        AuthPanel authPanel = new AuthPanel(service, this::showDashboard);
        dashboardPanel = new DashboardPanel(service, this::showAuth);

        cardPanel.add(authPanel,      "AUTH");
        cardPanel.add(dashboardPanel, "DASH");

        add(cardPanel);
        cardLayout.show(cardPanel, "AUTH");
    }

    private void showDashboard() {
        dashboardPanel.refreshAll();
        cardLayout.show(cardPanel, "DASH");
    }

    private void showAuth() {
        cardLayout.show(cardPanel, "AUTH");
    }
}
