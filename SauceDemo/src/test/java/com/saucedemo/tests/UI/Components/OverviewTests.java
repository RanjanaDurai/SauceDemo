package com.saucedemo.tests.UI.Components;

import org.testng.annotations.*;

import com.saucedemo.config.ConfigManager;
import com.saucedemo.pages.*;
import com.saucedemo.base.BaseTest;
import org.testng.Assert;

public class OverviewTests extends BaseTest
{
    @BeforeMethod(alwaysRun = true)
    public void overviewPageSetup()
    {
        getPage(LoginPage.class)
        .loginToApplication(ConfigManager.get("username"), ConfigManager.get("password"))
        .performCartActionOnProduct("Sauce Labs Backpack", "Add to cart")
        .clickShoppingCart()
        .clickCheckout()
        .fillCheckoutInformation(ConfigManager.get("FirstName"), ConfigManager.get("LastName"), ConfigManager.get("PostalCode"));  
    }

    @Test(groups={"Smoke"})
    public void verifyCancelOperation()
    {
        OverviewPage localOverviewPage= getPage(OverviewPage.class);
        localOverviewPage.clickCancelButton();
        Assert.assertTrue(localOverviewPage.isTransactionCancelled(), "Transaction was not cancelled successfully.");
    }

    @Test(groups={"Smoke"})
    public void verifyOrderCompletion()
    {
        OverviewPage localOverviewPage= getPage(OverviewPage.class);
        localOverviewPage.clickFinishButton();
        waitForNetworkIdle(getDriver());
        Assert.assertTrue(localOverviewPage.isOrderCompleted(), "Order was not completed successfully.");
    }
    
    @Test(groups={"Regression"})
    public void verifyItemsTotalPriceDetails()
    {
        OverviewPage localOverviewPage= getPage(OverviewPage.class);
        Assert.assertEquals(localOverviewPage.getItemsTotalPrice(), 
            "Item total: $"+String.format("%.2f", localOverviewPage.getAllOverviewItemsPrices()),
             "Items total price does not match.");
    }

    @Test(groups={"Regression"})
    public void verifyTotalPriceAfterTaxDetails()
    {
        OverviewPage localOverviewPage= getPage(OverviewPage.class);
        Assert.assertEquals(localOverviewPage.getFinalPrice(),
            "Total: $"+String.format("%.2f", localOverviewPage.getTotalPriceAfterTax()),
                "Items total price does not match.");
    }
     
}
