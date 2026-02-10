import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Converter {
    private final HttpClient client;

    public Converter() {
        this.client = HttpClient.newHttpClient();
    }

    private double getRate(String symbol) {
        URI url = URI.create("https://functions.yandexcloud.net/d4ed1i6t3f80hf0p7mer" + "?base=RUB&symbols=" + symbol);

        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(url)
                .header("Accept", "application/json")
                .build();

        try {
            HttpResponse.BodyHandler<String> handler = HttpResponse.BodyHandlers.ofString();
            HttpResponse<String> response = client.send(request, handler);

            if (response.statusCode() != 200) {
                System.out.println("Не удалось получить курс. Код ответа: " + response.statusCode());
                return 0.0;
            }

            JsonElement jsonElement = JsonParser.parseString(response.body());
            if (!jsonElement.isJsonObject()) {
                System.out.println("Ответ от сервера не соответствует ожидаемому.");
                return 0.0;
            }

            JsonObject jsonObject = jsonElement.getAsJsonObject();
            JsonObject ratesObject = jsonObject.getAsJsonObject("rates");
            if (ratesObject == null || !ratesObject.has(symbol)) {
                System.out.println("В ответе нет курса для валюты: " + symbol);
                return 0.0;
            }

            return ratesObject.get(symbol).getAsDouble();
        } catch (IOException | InterruptedException e) {
            System.out.println("Во время получения курса возникла ошибка. Повторите попытку позже.");
            return 0.0;
        }
    }

    public void convert(double rubles, int currency) {
        String symbol;
        String currencyName;

        if (currency == 1) {
            symbol = "USD";
            currencyName = "долларах";
        } else if (currency == 2) {
            symbol = "EUR";
            currencyName = "евро";
        } else if (currency == 3) {
            symbol = "JPY";
            currencyName = "иенах";
        } else {
            System.out.println("Неизвестная валюта");
            return;
        }

        double rate = getRate(symbol);
        if (rate <= 0.0) {
            System.out.println("Не удалось выполнить конвертацию: курс недоступен.");
            return;
        }

        double result = rubles * rate;

        System.out.println("Ваши сбережения в " + currencyName + ": " + result + " " + symbol);
    }
}