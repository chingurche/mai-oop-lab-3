package wallet;

public class Wallet {
    private float balance;

    public Wallet(float startBalance) {
        if (startBalance < 0) {
            throw new IllegalArgumentException("start balance must not be negative");
        }
        this.balance = startBalance;
    }

    private void increaseBalance(float value) {
        if (value <= 0) {
            throw new IllegalArgumentException("value must be positive");
        }
        balance += value;
    }

    private void decreaseBalance(float value) {
        if (value <= 0) {
            throw new IllegalArgumentException("value must be positive");
        }
        if ((balance - value) < 0) {
            throw new IllegalArgumentException(
                    "balance(%.2f) lower than value(%.2f)"
                            .formatted(balance, value));
        }
        balance -= value;
    }

    public void transfer(Wallet other, float value) {
        decreaseBalance(value);
        other.increaseBalance(value);
    }

    public float getBalance() {
        return balance;
    }
}
