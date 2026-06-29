package wallet.service;

import wallet.model.Account;
import wallet.model.Currency;

import java.util.*;

public class WalletService {

    private final Map<String, Account> accountsByEmail = new LinkedHashMap<>();
    private Account currentAccount = null;

    // ── Registro / Login ──────────────────────────────────────────────────────

    /** Crea una cuenta nueva. Devuelve null si el email ya existe. */
    public Account register(String owner, String email, String pin, double initialBalance) {
        String key = email.toLowerCase().trim();
        if (accountsByEmail.containsKey(key)) return null;
        Account acc = new Account(owner, email, pin, initialBalance);
        accountsByEmail.put(key, acc);
        return acc;
    }

    /** Inicia sesión. Devuelve la cuenta o null si falla. */
    public Account login(String email, String pin) {
        Account acc = accountsByEmail.get(email.toLowerCase().trim());
        if (acc != null && acc.checkPin(pin)) {
            currentAccount = acc;
            return acc;
        }
        return null;
    }

    public void logout() { currentAccount = null; }

    public Account getCurrentAccount() { return currentAccount; }

    // ── Operaciones delegadas ─────────────────────────────────────────────────

    public boolean deposit(double amount, Currency currency, String note) {
        if (currentAccount == null) return false;
        return currentAccount.deposit(amount, currency, note);
    }

    public boolean withdraw(double amount, Currency currency, String note) {
        if (currentAccount == null) return false;
        return currentAccount.withdraw(amount, currency, note);
    }

    public void switchDisplayCurrency(Currency target) {
        if (currentAccount == null) return;
        currentAccount.switchDisplayCurrency(target);
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accountsByEmail.values());
    }
}
