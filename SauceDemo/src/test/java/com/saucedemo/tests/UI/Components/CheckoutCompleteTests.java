package com.saucedemo.tests.UI.Components;

import org.testng.annotations.BeforeMethod;

// import com.saucedemo.config.ConfigManager;
import com.saucedemo.pages.*;
import com.saucedemo.base.BaseTest;


public class CheckoutCompleteTests extends BaseTest
{
    ProductPage productPage;
    CheckoutCompletePage checkoutCompletePage;

    @BeforeMethod(alwaysRun=true)
    public void checkoutCompletePageSetup()
    {
    //     this.checkoutCompletePage= new LoginPage(getDriver())
    //                                     .loginToApplication(ConfigManager.get("username"),ConfigManager.get("password"))
    //                                     .performCartActionOnProduct(productPage.getRandomProductName(), "Add to Cart" )
    //                                     .clickShoppingCart()
    //                                     .clickCheckout()
    //                                     .fillCheckoutInformation(ConfigManager.get("FirstName"),ConfigManager.get("LastName"), ConfigManager.get("PostalCode"));
    }
}
