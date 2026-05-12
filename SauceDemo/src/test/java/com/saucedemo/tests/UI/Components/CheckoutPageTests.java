package com.saucedemo.tests.UI.Components;

import org.testng.annotations.*;
import com.saucedemo.pages.*;
import com.saucedemo.base.BaseTest;
import com.saucedemo.config.ConfigManager;
import java.time.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import com.saucedemo.utils.DDTFileHandling;


public class CheckoutPageTests extends BaseTest
{
    ProductPage productPage;
    CheckoutPage checkoutPage;

    @BeforeMethod(alwaysRun= true)
    public void checkoutPageSetup() 
    {
        getPage(LoginPage.class)
        .loginToApplication(ConfigManager.get("username"), ConfigManager.get("password"))
        .performCartActionOnProduct("Sauce Labs Backpack", "Add to cart")
        .clickShoppingCart()
        .clickCheckout();
    }

    @Test(groups={"Smoke"})
    public void verifyCancelOperation()
    {
        CheckoutPage localCheckoutPage = getPage(CheckoutPage.class);
        localCheckoutPage.clickCancel();
        new WebDriverWait(getDriver(), Duration.ofSeconds(5));
        Assert.assertTrue(localCheckoutPage.isOnCartPage(), "Did not navigate back to cart page after clicking cancel.");
    }

    @Test(groups={"Regression"}, dataProvider = "excelDataforCheckout")
    public void verifyCheckoutInformation(String Scenario, String firstName, String lastName, String postalCode, String expectedError, String Type) 
    {
        CheckoutPage localCheckoutPage = getPage(CheckoutPage.class);
        localCheckoutPage.fillCheckoutInformation(firstName, lastName, postalCode);        
        
        switch (Type.toUpperCase()) 
        {
            case "URLCHECK":
                Assert.assertTrue(getDriver().getCurrentUrl().contains(expectedError));
                break;

            case "ERRORCHECK":
                String actualError = localCheckoutPage.getErrorMessage().toLowerCase();
                String expected = expectedError.toLowerCase().trim();
                System.out.println("COMPARING: [" + actualError + "] WITH [" + expected + "]");
                Assert.assertTrue(actualError.contains(expected));
                break;
        }
    }

    @DataProvider(name = "excelDataforCheckout", parallel = true)
    public Object[][] getDataFromExcel() 
    {
        return DDTFileHandling.getTestData("CheckoutData");
    }


}