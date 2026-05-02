package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

import com.saucedemo.base.BasePage;

public class CartPage extends BasePage 
{
    ProductPage productPage;

    public CartPage(WebDriver driver) 
    {
        super(driver);
    }


    @FindBy(name = "continue-shopping")
    private WebElement continueShoppingButton;

    @FindBy(xpath = "//button[text()='Checkout' or normalize-space(.)='Checkout']")
    private WebElement checkoutButton;

    public ProductPage continueShopping() 
    {
        continueShoppingButton.click();
        return new ProductPage(driver);
    }

    public CheckoutPage clickCheckout() 
    {
        checkoutButton.click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(ExpectedConditions.textToBePresentInElementLocated(By.xpath("//span[@data-test='title']"), "Checkout: Your Information"));
        return new CheckoutPage(driver);
    }

    public List<String> getAllCartItems() 
    {
        List<String> cartItems = driver.findElements(By.className("cart_item")).stream()
                                .map(item -> item.findElement(By.className("inventory_item_name")).getText())
                                .collect(Collectors.toList());
        return cartItems;
    }

    public List<Double> getAllCartItemsPrices() 
    {
        productPage = new ProductPage(driver); 
        List<String> actualData = productPage.getAttributesViaJS("inventory_item_price");
        List<Double> actualPrices = actualData.stream()
                                        .map(Double::parseDouble)
                                        .collect(Collectors.toList());
        return actualPrices;
    }

    public String getRandomCartItemName()
    {
        List<String> cartItems = getAllCartItems();
        Random random = new Random();
        String randomItem = cartItems.get(random.nextInt(cartItems.size()));
        return randomItem;
    }

    public boolean isOnProductPage() 
    {
        return driver.getTitle().equals("Products");
    }

    public boolean isOnCheckoutPage() 
    {
        return driver.getTitle().equals("Checkout: Your Information");
    }
}
