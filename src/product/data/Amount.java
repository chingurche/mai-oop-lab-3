package product.data;

public class Amount {
    private float value;
    private String unit;

    public Amount(float value, String unit) {
        setValue(value);
        setUnit(unit);
    }

    private void setValue(float value) {
        if (value <= 0) {
            throw new IllegalArgumentException("amount value must be positive");
        }
        this.value = value;
    }
    private void setUnit(String unit) {
        this.unit = unit;
    }

    @Override
    public String toString() {
        return value + unit;
    }
}
