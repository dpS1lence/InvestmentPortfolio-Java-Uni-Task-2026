package app;

import java.util.Locale;

public class Holding {
    private int assetId;
    private String symbol;
    private String name;
    private String type;
    private String currency;
    private double quantity;
    private double avgPrice;
    private double currentPrice;

    public Holding(int assetId, String symbol, String name, String type,
            String currency, double quantity, double avgPrice, double currentPrice) {
        this.assetId = assetId;
        this.symbol = symbol;
        this.name = name;
        this.type = type;
        this.currency = currency;
        this.quantity = quantity;
        this.avgPrice = avgPrice;
        this.currentPrice = currentPrice;
    }

    public int getAssetId() {
        return assetId;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getCurrency() {
        return currency;
    }

    public double getQuantity() {
        return quantity;
    }

    public double getAvgPrice() {
        return avgPrice;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public double getValue() {
        return quantity * currentPrice;
    }

    public double getCost() {
        return quantity * avgPrice;
    }

    public double getProfit() {
        return getValue() - getCost();
    }

    public double getProfitPercent() {
        if (avgPrice <= 0) {
            return 0;
        }
        return (currentPrice - avgPrice) / avgPrice * 100.0;
    }

    public Object[] getProperties() {
        return new Object[] {
            symbol,
            name,
            type,
            quantity,
            String.format(Locale.US, "%.2f", avgPrice),
            String.format(Locale.US, "%.2f", currentPrice),
            String.format(Locale.US, "%.2f", getValue()),
            currency,
            getProfit(),
            getProfitPercent()
        };
    }
}
