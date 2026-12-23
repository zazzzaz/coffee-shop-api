package ru.coffeeshop;

import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

@Epic("Сервис сети кофеен")
@Feature("Фронтенд и E2E тесты (Java Selenide)")
@Story("Панель управления Django и Swagger UI")
@DisplayName("E2E: Проверка UI интерфейса кофейни")
public class DjangoAppTest extends BaseTest {

    @Test
    @DisplayName("Проверка страницы входа в Django Admin")
    @Description("Тест проверяет доступность панели администрирования Django и наличие полей логина")
    @Severity(SeverityLevel.BLOCKER)
    @Owner("QA Automation")
    void testDjangoAdminLoginPage() {
        openAdminPage();
        verifyAdminElements();
    }

    @Test
    @DisplayName("Проверка валидации: ошибка при неверном пароле в Admin")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("QA Automation")
    void testAdminNegativeLogin() {
        openAdminPage();
        performLogin("wrong_barista", "wrong_password");
        verifyLoginErrorMessage();
    }

    @Test
    @DisplayName("Проверка работы Swagger UI и выполнения GET /api/categories/")
    @Severity(SeverityLevel.NORMAL)
    @Owner("QA Automation")
    void testSwaggerUiCategoriesEndpoint() {
        openSwaggerPage();
        executeGetCategories();
    }

    @Test
    @DisplayName("Проверка падения теста (для проверки генерации скриншота в Allure)")
    @Severity(SeverityLevel.MINOR)
    @Owner("QA Automation")
    void testIntentionalFailureForScreenshot() {
        openAdminPage();
        checkNonExistentElement();
    }

    @Step("Открываем страницу Django Admin")
    void openAdminPage() {
        open("/admin/login/");
    }

    @Step("Проверяем наличие формы входа Django")
    void verifyAdminElements() {
        $("#id_username").shouldBe(visible);
        $("#id_password").shouldBe(visible);
        $("input[type='submit']").shouldBe(visible);
    }

    @Step("Вводим логин '{username}' и пароль")
    void performLogin(String username, String password) {
        $("#id_username").setValue(username);
        $("#id_password").setValue(password);
        $("input[type='submit']").click();
    }

    @Step("Проверяем сообщение об ошибке авторизации")
    void verifyLoginErrorMessage() {
        $(".errornote").shouldBe(visible);
    }

    @Step("Открываем документацию Swagger UI")
    void openSwaggerPage() {
        open("/api/docs/");
        $(".title").shouldBe(visible).shouldHave(text("Coffee Shop API"));
    }

    @Step("Выполняем тестовый запрос GET /api/categories/ в Swagger")
    void executeGetCategories() {
        $("#operations-categories-categories_list .opblock-summary-control").shouldBe(visible).click();
        $("#operations-categories-categories_list .try-out__btn").shouldBe(visible).click();
        $("#operations-categories-categories_list .execute").shouldBe(visible).click();
        $("#operations-categories-categories_list .live-responses-table td.response-col_status:not(.col_header)")
                .shouldBe(visible)
                .shouldHave(text("200"));
    }

    @Step("Ищем несуществующий элемент (тест должен упасть со скриншотом)")
    void checkNonExistentElement() {
        $("#non-existent-espresso-button").shouldBe(visible);
    }
}
