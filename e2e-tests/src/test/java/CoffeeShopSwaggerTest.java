import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.*;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.withText;
import static com.codeborne.selenide.Selenide.*;

@Epic("Coffee Shop API — E2E Тестирование")
@Feature("Swagger UI документация и эндпоинты")
public class CoffeeShopSwaggerTest {

    private static final String BASE_URL = "http://127.0.0.1:8000";

    @BeforeAll
    static void setup() {
        Configuration.browser = "chrome";
        Configuration.headless = true;
        Configuration.timeout = 15000;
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
        $(".opblock-tag-section").shouldBe(visible);
        $(withText("categories")).shouldBe(visible);
        $(withText("dishes")).shouldBe(visible);
    }

    @Test
    @DisplayName("Выполнение GET /api/categories/ через интерфейс Swagger UI")
    @Severity(SeverityLevel.NORMAL)
    void testExecuteGetCategoriesInSwagger() {
        open(BASE_URL + "/api/docs/");
        $("#operations-categories-categories_list .opblock-summary-control").shouldBe(visible).click();
        $("#operations-categories-categories_list .try-out__btn").shouldBe(visible).click();
        $("#operations-categories-categories_list .execute").shouldBe(visible).click();
        $("#operations-categories-categories_list .live-responses-table td.response-col_status:not(.col_header)")
                .shouldBe(visible)
                .shouldHave(text("200"));
    }


}
