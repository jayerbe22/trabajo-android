package wallet.model;

public enum Currency {
    CLP("Peso Chileno", "CLP", 1.0),
    USD("Dólar Americano", "USD", 0.00106),
    EUR("Euro", "EUR", 0.00097),
    BTC("Bitcoin", "BTC", 0.0000000165),
    ARS("Peso Argentino", "ARS", 1.08);

    private final String displayName;
    private final String code;
    private final double rateFromCLP; // tasa respecto al CLP

    Currency(String displayName, String code, double rateFromCLP) {
        this.displayName = displayName;
        this.code = code;
        this.rateFromCLP = rateFromCLP;
    }

    public String getDisplayName() { return displayName; }
    public String getCode()        { return code; }
    public double getRateFromCLP() { return rateFromCLP; }

    /** Convierte un monto desde esta moneda a CLP */
    public double toCLP(double amount) {
        return amount / rateFromCLP;
    }

    /** Convierte un monto desde CLP a esta moneda */
    public double fromCLP(double clpAmount) {
        return clpAmount * rateFromCLP;
    }

    /** Convierte un monto desde esta moneda a la moneda destino */
    public double convertTo(double amount, Currency target) {
        double inCLP = this.toCLP(amount);
        return target.fromCLP(inCLP);
    }

    @Override
    public String toString() {
        return code + " - " + displayName;
    }
}
