import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.*;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;

@Epic("Coffee Shop API — E2E Тестирование")
@Feature("Swagger UI документация и эндпоинты")
public class CoffeeShopSwaggerTest {

    private static final String BASE_URL = "https://coffee-shop-api-zaz.msk1.amvera.tech/api/docs/";

    @BeforeAll
    static void setup() {
        Configuration.browser = "chrome";
        Configuration.headless = true;
        Configuration.timeout = 10000;
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide()
                .screenshots(true)
                .savePageSource(false));
    }

    @Test
    @DisplayName("Проверка загрузки главной страницы Swagger UI и заголовка API")
    @Severity(SeverityLevel.BLOCKER)
    void testSwaggerPageLoads() {
        open(BASE_URL + "/api/docs/");
        $(".title").shouldBe(visible).shouldHave(text("Coffee Shop API"));
    }

    @Test
    @DisplayName("Проверка наличия разделов категорий и блюд в документации")
    @Severity(SeverityLevel.CRITICAL)
    void testEndpointsVisibleInSwagger() {
        open(BASE_URL + "/api/docs/");
        $(byText("/api/categories/")).shouldBe(visible);
        $(byText("/api/dishes/")).shouldBe(visible);
    }

    @Test
    @DisplayName("Выполнение GET /api/categories/ через интерфейс Swagger UI")
    @Severity(SeverityLevel.NORMAL)
    void testExecuteGetCategoriesInSwagger() {
        open(BASE_URL + "/api/docs/");
        $(byText("/api/categories/")).click();
        $(".try-out__btn").shouldBe(visible).click();
        $(".execute").shouldBe(visible).click();
        $(".responses-table .response-col_status").shouldBe(visible).shouldHave(text("200"));
    }
}
