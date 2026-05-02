package com.saucedemo.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.*;
import com.saucedemo.base.BasePage;
import java.util.*;

public class OverviewPage extends BasePage
{
    CartPage cartPage;

    public OverviewPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(name ="cancel")
    private WebElement cancelButton;

    @FindBy(name ="finish")
    private WebElement finishButton;

    @FindBy(className  ="summary_subtotal_label")
    private WebElement itemsTotalPrice;
    
    @FindBy(className  ="summary_tax_label")
    private WebElement taxApplied;

    @FindBy(className  ="summary_total_label")
    private WebElement totalPrice;

    public ProductPage clickCancelButton()
    {
        cancelButton.click();
        return new ProductPage(driver);
    }

    public CheckoutCompletePage clickFinishButton()
    {
        finishButton.click();
        return new CheckoutCompletePage(driver);
    }

    public String getItemsTotalPrice()
    {
        return itemsTotalPrice.getText();
    }

    public String getTaxApplied()
    {
        return taxApplied.getText();
    }

    public String getFinalPrice()
    {
        return totalPrice.getText();
    }

    public boolean isTransactionCancelled()
    {
        return driver.getTitle().equals("Products");
    }

    public boolean isOrderCompleted()
    {
        return driver.getTitle().equals("Checkout: Complete!");
    }
    
    public List<String> getAllOverviewItems() 
    {
        return cartPage.getAllCartItems();
    }

    public Double getAllOverviewItemsPrices() 
    {
        double expectedItemsTotalPrice =0;
        for(Double price : cartPage.getAllCartItemsPrices())
        {
            expectedItemsTotalPrice += price;
        }
        return expectedItemsTotalPrice;
    }

    public Double getTotalPriceAfterTax()
    {
        double itemTotalPrice = Double.parseDouble(getItemsTotalPrice().replace("Item total: $", ""));
        double taxAmount = Double.parseDouble(getTaxApplied().replace("Tax: $", ""));
        return itemTotalPrice + taxAmount;
    }
    

}
