package tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import config.WebConfig;
import helpers.Attach;
import io.qameta.allure.selenide.AllureSelenide;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.HashMap;
import java.util.Map;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.WebDriverRunner.hasWebDriverStarted;

public class BaseTest {

    private static final WebConfig webConfig = ConfigFactory.create(WebConfig.class, System.getProperties());

    @BeforeAll
    static void setup() {
        Configuration.browser = webConfig.getBrowser();
        Configuration.browserSize = webConfig.getBrowserSize();
        Configuration.browserVersion = webConfig.getBrowserVersion();
        Configuration.baseUrl = webConfig.getBaseUrl();
        Configuration.headless = webConfig.isHeadless();
        Configuration.remote = webConfig.getRemoteUrl().isBlank()
                ? null
                : webConfig.getRemoteUrl();

        Configuration.savePageSource = true;
        Configuration.screenshots = true;

        ChromeOptions options = new ChromeOptions();

        // 1. Обязательные аргументы для Chrome в контейнерах Docker/Selenoid
        options.addArguments("--lang=en-US");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");

        options.setExperimentalOption(
                "prefs",
                Map.of("intl.accept_languages", "en-US,en")
        );

        // 2. Настройки Selenoid с явным разрешением виртуального экрана
        if (Configuration.remote != null) {
            Map<String, Object> selenoidOptions = new HashMap<>();
            selenoidOptions.put("enableVNC", true);
            selenoidOptions.put("enableVideo", true);
            selenoidOptions.put("screenResolution", "1920x1080x24"); // Передаем глубину цвета для Xvfb

            options.setCapability("selenoid:options", selenoidOptions);
        }

        Configuration.browserCapabilities = options;
    }

    @BeforeEach
    void addAllureListener() {
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide()
                        .screenshots(true)
                        .savePageSource(true)
        );
    }

    @AfterEach
    void addAttachments() {
        String sessionId = null;

        try {
            if (hasWebDriverStarted()) {
                Attach.screenshotAs("Last screenshot");
                Attach.pageSource();
                Attach.browserConsoleLogs();

                if (Configuration.remote != null) {
                    // Запоминаем sessionId до закрытия драйвера
                    sessionId = Selenide.sessionId().toString();
                }
            }
        } finally {
            SelenideLogger.removeListener("AllureSelenide");
            closeWebDriver(); // Закрываем драйвер -> Selenoid завершает и сохраняет видео
        }

        // Прикрепляем видео ПОСЛЕ закрытия драйвера
        if (sessionId != null) {
            Attach.addVideo(sessionId);
        }
    }
}
