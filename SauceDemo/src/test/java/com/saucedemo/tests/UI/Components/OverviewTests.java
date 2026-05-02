package com.saucedemo.tests.UI.Components;

import org.testng.annotations.*;

import com.saucedemo.config.ConfigManager;
import com.saucedemo.pages.*;
import com.saucedemo.base.BaseTest;
import org.testng.Assert;

public class OverviewTests extends BaseTest
{
    ProductPage productPage;
    OverviewPage overviewPage;

    @BeforeMethod(alwaysRun = true)
    public void overviewPageSetup()
    {
        LoginPage loginPage = new LoginPage(getDriver());
        productPage = loginPage.loginToApplication(ConfigManager.get("username"),ConfigManager.get("password"));
        this.overviewPage= this.productPage                                        
                                .performCartActionOnProduct(productPage.getRandomProductName(),"Add to cart")
                                .clickShoppingCart()
                                .clickCheckout()
                                .fillCheckoutInformation(ConfigManager.get("FirstName"), ConfigManager.get("LastName"), ConfigManager.get("PostalCode"));  
    }

    @Test(groups={"Smoke"})
    public void verifyCancelOperation()
    {
        overviewPage.clickCancelButton();
        Assert.assertTrue(overviewPage.isTransactionCancelled(), "Transaction was not cancelled successfully.");
    }

    @Test(groups={"Smoke"})
    public void verifyOrderCompletion()
    {
        overviewPage.clickFinishButton();
        Assert.assertTrue(overviewPage.isOrderCompleted(), "Order was not completed successfully.");
    }
    
    @Test(groups={"Regression"})
    public void verifyItemsTotalPriceDetails()
    {
        Assert.assertEquals(overviewPage.getItemsTotalPrice(), 
            "Item total: $"+String.format("%.2f", overviewPage.getAllOverviewItemsPrices()),
             "Items total price does not match.");
    }

    @Test(groups={"Regression"})
    public void verifyTotalPriceAfterTaxDetails()
    {
        Assert.assertEquals(overviewPage.getFinalPrice(),
            "Item total: $"+String.format("%.2f", overviewPage.getTotalPriceAfterTax()),
                "Items total price does not match.");
    }
     
}
