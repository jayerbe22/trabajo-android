package wallet.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Account {

    private final String id;
    private final String owner;
    private final String email;
    private final String pin;
    private double balance;          // balance siempre en CLP internamente
    private Currency displayCurrency;
    private final List<Transaction> transactions;

    public Account(String owner, String email, String pin, double initialBalance) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.owner = owner;
        this.email = email.toLowerCase().trim();
        this.pin = pin;
        this.balance = initialBalance;
        this.displayCurrency = Currency.CLP;
        this.transactions = new ArrayList<>();
    }

    // ── Acceso ────────────────────────────────────────────────────────────────

    public String getId()            { return id; }
    public String getOwner()         { return owner; }
    public String getEmail()         { return email; }
    public boolean checkPin(String p){ return pin.equals(p); }

    /** Balance en CLP (base interna). */
    public double getBalance()       { return balance; }

    /** Balance en la moneda de visualización elegida. */
    public double getDisplayBalance()  { return displayCurrency.fromCLP(balance); }
    public Currency getDisplayCurrency() { return displayCurrency; }
    public void setDisplayCurrency(Currency c) { this.displayCurrency = c; }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // ── Operaciones ───────────────────────────────────────────────────────────

    /**
     * Deposita un monto en la moneda indicada.
     * @return true si la operación fue exitosa.
     */
    public boolean deposit(double amount, Currency currency, String note) {
        if (amount <= 0) return false;
        double inCLP = currency.toCLP(amount);
        balance += inCLP;
        String desc = String.format("Ingreso de %.4f %s%s",
                amount, currency.getCode(),
                note.isBlank() ? "" : " — " + note);
        transactions.add(new Transaction(
                Transaction.Type.DEPOSIT, amount, currency, desc, balance));
        return true;
    }

    /**
     * Retira un monto en la moneda indicada.
     * @return true si la operación fue exitosa, false si saldo insuficiente.
     */
    public boolean withdraw(double amount, Currency currency, String note) {
        if (amount <= 0) return false;
        double inCLP = currency.toCLP(amount);
        if (inCLP > balance) return false;
        balance -= inCLP;
        String desc = String.format("Retiro de %.4f %s%s",
                amount, currency.getCode(),
                note.isBlank() ? "" : " — " + note);
        transactions.add(new Transaction(
                Transaction.Type.WITHDRAWAL, amount, currency, desc, balance));
        return true;
    }

    /**
     * Convierte el saldo de visualización a otra moneda (solo cambia la moneda
     * de visualización; el balance CLP no varía).
     */
    public void switchDisplayCurrency(Currency target) {
        String desc = String.format("Visualización cambiada de %s a %s",
                displayCurrency.getCode(), target.getCode());
        transactions.add(new Transaction(
                Transaction.Type.CONVERSION, getDisplayBalance(), target, desc, balance));
        displayCurrency = target;
    }
}
