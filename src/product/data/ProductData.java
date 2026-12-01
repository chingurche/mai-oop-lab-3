package product.data;

public class ProductData {
    private String name;
    private Amount amount;
    private String description;

    public ProductData(String name, Amount amount, String description) {
        setName(name);
        setAmount(amount);
        setDescription(description);
    }

    private void setName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("name must not be null or empty");
        }
        this.name = name;
    }
    private void setAmount(Amount amount) {
        this.amount = amount;
    }
    private void setDescription(String description) {
        this.description = description;
    }

    public String getName() {
        return name;
    }
    public Amount getAmount() {
        return amount;
    }
    public String getDescription() {
        return description;
    }
}
