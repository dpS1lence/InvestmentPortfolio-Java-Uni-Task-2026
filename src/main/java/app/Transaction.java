package app;

public class Transaction {
    private int id;
    private int userId;
    private int assetId;
    private String assetSymbol;
    private String assetName;
    private String currency;
    private String type;
    private double quantity;
    private double price;
    private double fee;
    private String tradeDate;
    private String note;

    public Transaction(int id, int userId, int assetId, String assetSymbol, String assetName,
            String currency, String type, double quantity, double price, double fee,
            String tradeDate, String note) {
        this.id = id;
        this.userId = userId;
        this.assetId = assetId;
        this.assetSymbol = assetSymbol;
        this.assetName = assetName;
        this.currency = currency;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
        this.fee = fee;
        this.tradeDate = tradeDate;
        this.note = note;
    }

    public Transaction(int id, int userId, int assetId, String type,
            double quantity, double price, double fee, String tradeDate, String note) {
        this(id, userId, assetId, "", "", "", type, quantity, price, fee, tradeDate, note);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getAssetId() {
        return assetId;
    }

    public void setAssetId(int assetId) {
        this.assetId = assetId;
    }

    public String getAssetSymbol() {
        return assetSymbol;
    }

    public void setAssetSymbol(String assetSymbol) {
        this.assetSymbol = assetSymbol;
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public String getTradeDate() {
        return tradeDate;
    }

    public void setTradeDate(String tradeDate) {
        this.tradeDate = tradeDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public double getTotal() {
        return quantity * price;
    }

    @Override
    public String toString() {
        return tradeDate + " " + type + " " + quantity + " " + assetSymbol;
    }

    public Object[] getProperties() {
        return new Object[] {
            tradeDate,
            assetSymbol,
            assetName,
            type,
            quantity,
            price,
            fee,
            currency,
            note == null ? "" : note
        };
    }
}
