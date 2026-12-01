package stock;

public class Stock {
    private Stockable sample;
    private int quantity = 0;
    private float pricePerUnit;

    public Stock(Stockable sample, float pricePerUnit) {
        setSample(sample);
        setPricePerUnit(pricePerUnit);
    }

    private void setSample(Stockable sample) {
        this.sample = sample;
    }
    public void increaseQuantity(int value) {
        if (value <= 0) {
            throw new IllegalArgumentException("value must be positive");
        }
        this.quantity += value;
    }
    public void decreaseQuantity(int value) {
        if (value <= 0) {
            throw new IllegalArgumentException("value must be positive");
        }
        if ((this.quantity - value) < 0) {
            throw new IllegalArgumentException(
                    "quantity(%d) lower than value(%d)".formatted(quantity, value));
        }
        this.quantity -= value;
    }
    private void setPricePerUnit(float pricePerUnit) {
        if (pricePerUnit <= 0) {
            throw new IllegalArgumentException("price must be positive");
        }
        this.pricePerUnit = pricePerUnit;
    }

    public Stockable getSample() {
        return sample;
    }
    public int getQuantity() {
        return quantity;
    }

    public float getPricePerUnit() {
        return pricePerUnit;
    }
}
