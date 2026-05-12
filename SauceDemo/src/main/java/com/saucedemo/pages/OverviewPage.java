package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.*;
import com.saucedemo.base.BasePage;

public class OverviewPage extends BasePage
{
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
        return getPageTitle().contains("Products");
    }

    public boolean isOrderCompleted()
    {

        return getPageTitle().contains("Checkout: Complete!");
    }

    public Double getAllOverviewItemsPrices() 
    {
        return driver.findElements(By.className("inventory_item_price"))
                 .stream()
                 .mapToDouble(e -> Double.parseDouble(e.getText().replace("$", "")))
                 .sum();
    }

    public Double getTotalPriceAfterTax()
    {
        double itemTotalPrice = Double.parseDouble(getItemsTotalPrice().replace("Item total: $", ""));
        double taxAmount = Double.parseDouble(getTaxApplied().replace("Tax: $", ""));
        return itemTotalPrice + taxAmount;
    }
    

}
