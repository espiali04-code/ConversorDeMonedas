import java.time.LocalDateTime;

public class ConversionRecord {
    private final LocalDateTime timestamp;
    private final String base;
    private final String target;
    private final double amount;
    private final double rate;
    private final double result;

    public ConversionRecord(LocalDateTime timestamp, String base, String target,
                            double amount, double rate, double result) {
        this.timestamp = timestamp;
        this.base = base;
        this.target = target;
        this.amount = amount;
        this.rate = rate;
        this.result = result;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getBase() { return base; }
    public String getTarget() { return target; }
    public double getAmount() { return amount; }
    public double getRate() { return rate; }
    public double getResult() { return result; }
}
