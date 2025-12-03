import java.util.Map;

public class CurrencyResponse {
    private String result;
    private String base_code;
    private Map<String, Double> conversion_rates;

    // getters (Gson usa reflexión, pero es buena práctica)
    public String getResult() { return result; }
    public String getBase_code() { return base_code; }
    public Map<String, Double> getConversion_rates() { return conversion_rates; }
}
