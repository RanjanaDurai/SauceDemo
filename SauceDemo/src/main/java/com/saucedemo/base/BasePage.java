package com.saucedemo.base;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.*;
import com.saucedemo.pages.*;

import org.openqa.selenium.WebElement;


public class BasePage 
{
    protected WebDriver driver;

    public BasePage(WebDriver driver) 
    {
        this.driver = driver;
        PageFactory.initElements(driver, this); 
    }

    @FindBy(xpath = "//span[@data-test='title']")
    private WebElement Title;

    @FindBy(css= "h3[data-test='error']")
    private WebElement ErrorMessage;

    @FindBy(className = "shopping_cart_link")
    private WebElement shoppingCartLink;

    @FindBy(id="react-burger-menu-btn")
    private WebElement menuButton;

    @FindBy(css=".shopping_cart_badge")
    private WebElement cartBadge;


    public String getPageTitle() 
    {
        return Title.getText();
    }

    public String getErrorMessage() 
    {
        try 
        {
            return driver.findElement(By.cssSelector("h3[data-test='error']")).getText();
        } 
        catch (Exception e) 
        {
            return "";
        }
    }
    
    public CartPage clickShoppingCart() 
    {
        shoppingCartLink.click();
        return new CartPage(driver);
    }

    public void toggleMenu()
    {
        menuButton.click();
    }

    public String getCartBadgeCount() 
    {
       try 
        {
            return driver.findElement(By.cssSelector(".shopping_cart_badge"))
                        .getText().trim();
        } 
        catch (Exception e) 
        {
            return "0";   
        }
    }

    public ProductPage performCartActionOnProduct(String productName, String buttonText) 
    {
        String xpath = "//div[text()='%s']/ancestor::div[contains(@class,'item')]//button[contains(.,'%s')]";
        driver.findElement(By.xpath(String.format(xpath, productName, buttonText))).click();
        return new ProductPage(driver);
    }
    
}
