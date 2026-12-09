package app;

public class Asset {
    private int id;
    private String symbol;
    private String name;
    private String type;
    private String currency;
    private double currentPrice;
    private String priceUpdated;

    public Asset(int id, String symbol, String name, String type,
            String currency, double currentPrice, String priceUpdated) {
        this.id = id;
        this.symbol = symbol;
        this.name = name;
        this.type = type;
        this.currency = currency;
        this.currentPrice = currentPrice;
        this.priceUpdated = priceUpdated;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public String getPriceUpdated() {
        return priceUpdated;
    }

    public void setPriceUpdated(String priceUpdated) {
        this.priceUpdated = priceUpdated;
    }

    @Override
    public String toString() {
        return symbol + " - " + name;
    }

    public Object[] getProperties() {
        return new Object[] {symbol, name, type, currentPrice, currency, priceUpdated};
    }
}
