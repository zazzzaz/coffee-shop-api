package ru.coffeeshop;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Allure;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.ByteArrayInputStream;

public class BaseTest {

    @BeforeAll
    static void setUp() {
        SelenideLogger.addListener("allure", new AllureSelenide()
                .screenshots(true)
                .savePageSource(true)
        );

        String envBaseUrl = System.getenv("BASE_URL");
        Configuration.baseUrl = (envBaseUrl != null) ? envBaseUrl : "http://127.0.0.1:8000";

        String chromeBin = System.getenv("CHROME_BIN");
        if (chromeBin != null) {
            Configuration.browserBinary = chromeBin;
        }
        String chromedriverPath = System.getenv("CHROMEDRIVER_PATH");
        if (chromedriverPath != null) {
            System.setProperty("webdriver.chrome.driver", chromedriverPath);
        }

        Configuration.browser = "chrome";
        Configuration.browserSize = "1920x1080";
        Configuration.headless = true;
        Configuration.timeout = 15000;

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--headless=new");
        Configuration.browserCapabilities = options;
    }

    @AfterEach
    void attachScreenshotAndPageSource() {
        if (WebDriverRunner.hasWebDriverStarted()) {
            byte[] screenshot = ((TakesScreenshot) WebDriverRunner.getWebDriver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Финальный скриншот экрана", "image/png", new ByteArrayInputStream(screenshot), "png");

            String pageSource = WebDriverRunner.source();
            Allure.addAttachment("Исходный код страницы (DOM)", "text/html", pageSource, "html");
        }
    }
}
