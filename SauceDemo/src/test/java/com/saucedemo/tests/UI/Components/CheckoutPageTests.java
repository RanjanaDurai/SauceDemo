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
       this.productPage= new LoginPage(getDriver()).loginToApplication(ConfigManager.get("username"), ConfigManager.get("password"));
        
        this.checkoutPage = this.productPage
                            .performCartActionOnProduct(this.productPage.getRandomProductName(), "Add to cart")
                            .clickShoppingCart()
                            .clickCheckout();
    }

    @Test(groups={"Smoke"})
    public void verifyCancelOperation()
    {
        checkoutPage.clickCancel();
        new WebDriverWait(getDriver(), Duration.ofSeconds(5));
        Assert.assertTrue(checkoutPage.isOnCartPage(), "Did not navigate back to cart page after clicking cancel.");
    }

    @Test(groups={"Regression"}, dataProvider = "excelDataforCheckout")
    public void verifyCheckoutInformation(String Scenario, String firstName, String lastName, String postalCode, String expectedError, String Type) 
    {
        checkoutPage.fillCheckoutInformation(firstName, lastName, postalCode);
        System.out.println("Filled checkout information for: " + Scenario + ", First Name: " + firstName + ", Last Name: " + lastName + ", Postal Code: " + postalCode +", Expected Error: " + expectedError+", Actual Error: " + checkoutPage.getErrorMessage());

        switch (Type.toUpperCase()) 
        {
            case "URLCHECK":
                Assert.assertTrue(getDriver().getCurrentUrl().contains(expectedError));
                break;

            case "ERRORCHECK":
                Assert.assertTrue(checkoutPage.getErrorMessage().contains(expectedError));
                break;
        }
    }

    @DataProvider(name = "excelDataforCheckout", parallel = true)
    public Object[][] getDataFromExcel() 
    {
        return DDTFileHandling.getTestData("CheckoutData");
    }


}