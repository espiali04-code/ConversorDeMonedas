import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class History {

    private final List<ConversionRecord> records = new ArrayList<>();

    public void addRecord(String base, String target, double amount, double rate, double result) {
        records.add(new ConversionRecord(LocalDateTime.now(), base, target, amount, rate, result));
    }

    public List<ConversionRecord> getAll() {
        return Collections.unmodifiableList(records);
    }

    public boolean isEmpty() {
        return records.isEmpty();
    }
}
