import com.google.gson.Gson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class ApiClient {

    // Lee API key desde variable de entorno por seguridad
    private final String API_KEY = System.getenv("EXCHANGE_API_KEY");
    private final String BASE_URL = "https://v6.exchangerate-api.com/v6/";
    private final HttpClient client;
    private final Gson gson;
    private final RateCache cache;

    public ApiClient() {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IllegalStateException("Falta EXCHANGE_API_KEY. Define la variable de entorno antes de ejecutar.");
        }
        this.client = HttpClient.newHttpClient();
        this.gson = new Gson();
        this.cache = new RateCache();
    }

    /**
     * Devuelve la tasa para convertir base -> target.
     * Usa cache por 10 minutos para no abusar de la API.
     */
    public double getRate(String base, String target) throws Exception {
        // intenta cache
        Map<String, Double> rates = cache.getRatesIfFresh(base);
        if (rates == null) {
            String url = BASE_URL + API_KEY + "/latest/" + base;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Error HTTP: " + response.statusCode() + " -> " + response.body());
            }

            CurrencyResponse cr = gson.fromJson(response.body(), CurrencyResponse.class);
            if (cr == null || cr.getConversion_rates() == null) {
                throw new RuntimeException("Respuesta inesperada de la API.");
            }
            rates = cr.getConversion_rates();
            cache.putRates(base, rates);
        }

        Double rate = rates.get(target);
        if (rate == null) {
            throw new RuntimeException("La moneda destino no está disponible en las tasas recibidas.");
        }
        return rate;
    }

    // opcional: método que devuelve todas las monedas disponibles por la API (a partir de una base)
    public Map<String, Double> getRatesForBase(String base) throws Exception {
        Map<String, Double> rates = cache.getRatesIfFresh(base);
        if (rates != null) return rates;
        String url = BASE_URL + API_KEY + "/latest/" + base;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Error HTTP: " + response.statusCode() + " -> " + response.body());
        }
        CurrencyResponse cr = gson.fromJson(response.body(), CurrencyResponse.class);
        if (cr == null || cr.getConversion_rates() == null) {
            throw new RuntimeException("Respuesta inesperada de la API.");
        }
        rates = cr.getConversion_rates();
        cache.putRates(base, rates);
        return rates;
    }
}
