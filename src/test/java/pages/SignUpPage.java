package pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$$;
import static data.TestData.SIGN_UP_PAGE_TITLE;

public class SignUpPage {

    // Elements
    private final SelenideElement pageTitle =
            $$("h1").findBy(text(SIGN_UP_PAGE_TITLE));

    //Actions
    @Step("Проверить заголовок страницы регистрации")
    public SignUpPage checkPageTitle() {
        pageTitle.shouldBe(visible)
                .shouldHave(exactText(SIGN_UP_PAGE_TITLE));
        return this;
    }
}
