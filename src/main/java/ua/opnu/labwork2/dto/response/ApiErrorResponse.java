package ua.opnu.labwork2.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Уніфікована структура відповіді про помилку")
public record ApiErrorResponse(

    @Schema(description = "Час виникнення помилки", example = "2025-06-01T10:00:00")
    LocalDateTime timestamp,

    @Schema(description = "HTTP статус-код помилки", example = "400")
    int status,

    @Schema(description = "Назва HTTP-статусу", example = "Bad Request")
    String error,

    @Schema(description = "Загальне повідомлення про помилку",
            example = "Помилка валідації вхідних даних")
    String message,

    @Schema(description = "URL запиту під час якого виникла помилка", example = "/couriers")
    String path,

    @Schema(description = "Деталі помилок валідації окремих полів. " +
                          "Присутнє тільки для помилок валідації (400). " +
                          "Ключ — назва поля, значення — повідомлення про помилку.",
            example = "{\"firstName\": \"Ім'я є обов'язковим\", \"phone\": \"Некоректний формат\"}")
    Map<String, String> errors

) {}
