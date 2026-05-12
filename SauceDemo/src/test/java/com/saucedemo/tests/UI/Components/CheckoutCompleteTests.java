package com.saucedemo.tests.UI.Components;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.Assert;
import com.saucedemo.pages.*;
import com.saucedemo.base.BaseTest;
import com.saucedemo.config.ConfigManager;
import java.time.*;


public class CheckoutCompleteTests extends BaseTest
{
    ProductPage productPage;
    CheckoutCompletePage checkoutCompletePage;

    @BeforeMethod(alwaysRun=true)
    public void checkoutCompletePageSetup()
    {
        getPage(LoginPage.class)
        .loginToApplication(ConfigManager.get("username"), ConfigManager.get("password"))
        .performCartActionOnProduct("Sauce Labs Backpack", "Add to cart")
        .clickShoppingCart()
        .clickCheckout()
        .fillCheckoutInformation(ConfigManager.get("FirstName"), ConfigManager.get("LastName"), ConfigManager.get("PostalCode"))
        .clickFinishButton();
    }

    @Test(groups={"Smoke"})
    public void verifyHomeNavigation()
    {
        CheckoutCompletePage lCompletePage = getPage(CheckoutCompletePage.class);
        lCompletePage.clickBackToHomeButton();
        new WebDriverWait(getDriver(), Duration.ofSeconds(5));
        Assert.assertTrue(lCompletePage.isOnHomePage(), "Navigation unsuccessfull");
    }

    @Test(groups={"Regression"})
    public void verifyCartBadgeUpdate()
    {
        CheckoutCompletePage lCompletePage = getPage(CheckoutCompletePage.class);
        Assert.assertTrue(lCompletePage.isCartBadgeEmpty(), "Cart badge is visible");

    }
}
