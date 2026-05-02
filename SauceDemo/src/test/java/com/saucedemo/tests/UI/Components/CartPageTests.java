package com.saucedemo.tests.UI.Components;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.saucedemo.config.ConfigManager;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductPage;
import com.saucedemo.base.BaseTest;
import org.testng.Assert;

public class CartPageTests extends BaseTest
{
    WebDriver wait;
    CartPage cartPage;
    ProductPage productPage;

    @BeforeMethod(alwaysRun= true)
    public void cartPageSetup()
    {
        LoginPage loginPage= new LoginPage(getDriver());
        this.productPage = loginPage
                            .loginToApplication(ConfigManager.get("username"), ConfigManager.get("password"));
        this.cartPage =this.productPage.performCartActionOnProduct(productPage.getRandomProductName(),"Add to cart")
                         .clickShoppingCart();
    }

    @Test(groups={"Regression"})
    public void verifyCartBadgeValue()
    {
        Assert.assertEquals(cartPage.getCartBadgeCount(), String.valueOf(cartPage.getAllCartItems().size()), "Cart badge value does not match the number of items in the cart.");
         
    }

    @Test(groups={"Regression"})
    public void verifyItemRemovalFromCart()
    {
        String itemToRemove = cartPage.getRandomCartItemName();
        cartPage.performCartActionOnProduct(itemToRemove, "Remove");
        Assert.assertFalse(cartPage.getAllCartItems().contains(itemToRemove), "Item was not removed from the cart.");
    }

    @Test(groups={"Smoke"})
    public void verifyCheckoutNavigation()
    {
        cartPage.clickCheckout();
        Assert.assertTrue(cartPage.isOnCheckoutPage(), "Did not navigate to checkout page");
    }

    @Test(groups={"Smoke"})
    public void verifyContinueShoppingNavigation()
    {
        cartPage.continueShopping();
        Assert.assertTrue(cartPage.isOnProductPage(), "Did not navigate to product page");
    }
}