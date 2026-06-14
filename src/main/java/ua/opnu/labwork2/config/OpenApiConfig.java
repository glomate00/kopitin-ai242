package ua.opnu.labwork2.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI deliveryManagementOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Сервіс управління доставкою замовлень")
                .version("1.0.0")
                .description("""
                    ## Система управління доставкою замовлень
                    
                    Бекенд-сервіс для автоматизації процесу доставки товарів клієнтам.
                    
                    ### Можливості системи:
                    - **Управління кур'єрами** — реєстрація, перегляд, оновлення та видалення кур'єрів; \
                    перегляд призначених доставок
                    - **Управління клієнтами** — ведення бази клієнтів, перегляд історії їхніх замовлень
                    - **Управління замовленнями** — створення замовлень, відстеження статусу доставки \
                    (PENDING → CONFIRMED → IN_PROGRESS → DELIVERED / CANCELLED), призначення кур'єрів
                    - **Управління товарами** — каталог товарів із вагою та описом
                    - **Управління позиціями замовлень** — зв'язок товарів і замовлень з вказанням кількості
                    - **Пошук** — повнотекстовий пошук по замовленнях, клієнтах та кур'єрах
                    - **Аналітика** — статистика замовлень, завантаженість кур'єрів
                    
                    ### Технічний стек:
                    Java 17, Spring Boot 3.2, Spring Data JPA, PostgreSQL, Bean Validation, Springdoc OpenAPI 2.5
                    
                    ### Бізнес-правила:
                    1. Email клієнта та телефон кур'єра є унікальними в системі
                    2. Статус замовлення може переходити лише вперед (не можна відкотити DELIVERED або CANCELLED)
                    3. Один і той самий товар не може бути доданий двічі до одного замовлення
                    4. Сутності з активними пов'язаними записами не можна видалити
                    5. Нове замовлення не може мати статус CANCELLED
                    """)
                .contact(new Contact()
                    .name("Копитін Ілля — Кафедра програмного забезпечення, OPNU")
                    .email("kopytyn@opnu.edu.ua")
                )
            );
    }
}
