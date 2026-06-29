package wallet.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Transaction {

    public enum Type { DEPOSIT, WITHDRAWAL, CONVERSION }

    private final String id;
    private final Type type;
    private final double amount;
    private final Currency currency;
    private final String description;
    private final LocalDateTime timestamp;
    private final double balanceAfter;

    public Transaction(Type type, double amount, Currency currency,
                       String description, double balanceAfter) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.description = description;
        this.timestamp = LocalDateTime.now();
        this.balanceAfter = balanceAfter;
    }

    public String getId()          { return id; }
    public Type getType()          { return type; }
    public double getAmount()      { return amount; }
    public Currency getCurrency()  { return currency; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public double getBalanceAfter(){ return balanceAfter; }

    public String getFormattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getTypeLabel() {
        return switch (type) {
            case DEPOSIT    -> "Ingreso";
            case WITHDRAWAL -> "Retiro";
            case CONVERSION -> "Conversión";
        };
    }
}
