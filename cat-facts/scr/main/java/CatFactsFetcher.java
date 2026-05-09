import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class CatFactsFetcher {

    private static final String CATS_API_URL =
            "https://raw.githubusercontent.com/netology-code/jd-homeworks/master/http/task1/cats";

    public static void main(String[] args) {
        // 1. Настраиваем HTTP-клиент с таймаутами
        CloseableHttpClient httpClient = HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)   // 5 сек на подключение
                        .setSocketTimeout(30000)   // 30 сек на чтение
                        .setRedirectsEnabled(false)
                        .build())
                .build();

        // 2. Создаём GET-запрос
        HttpGet request = new HttpGet(CATS_API_URL);

        // 3. Jackson-маппер для JSON
        ObjectMapper mapper = new ObjectMapper();

        // 4. Выполняем запрос (try-with-resources автоматически закроет response)
        try (CloseableHttpResponse response = httpClient.execute(request)) {

            // 4a. Проверяем статус ответа
            if (response.getStatusLine().getStatusCode() != 200) {
                System.err.println("Ошибка! HTTP статус: " + response.getStatusLine().getStatusCode());
                return;
            }

            // 4b. Читаем тело ответа (JSON)
            String jsonString = EntityUtils.toString(response.getEntity());

            // 4c. Превращаем JSON в список объектов CatFact
            List<CatFact> allFacts = mapper.readValue(jsonString, new TypeReference<List<CatFact>>() {});

            // 5. Фильтрация: оставляем только те факты, у которых upvotes != null И upvotes > 0
            List<CatFact> votedFacts = allFacts.stream()
                    .filter(fact -> fact.getUpvotes() != null && fact.getUpvotes() > 0)
                    .collect(Collectors.toList());

            // 6. Вывод результата
            if (votedFacts.isEmpty()) {
                System.out.println("Нет фактов, за которые проголосовали (upvotes > 0).");
            } else {
                System.out.println("Найдено фактов с голосами: " + votedFacts.size());
                votedFacts.forEach(System.out::println);
            }

        } catch (IOException e) {
            System.err.println("Ошибка при выполнении запроса или парсинге JSON:");
            e.printStackTrace();
        } finally {
            // 7. Закрываем HTTP-клиент (освобождаем ресурсы)
            try {
                httpClient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}