package com.saucedemo.pages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.WebElement;
import com.saucedemo.base.BasePage;


public class CheckoutCompletePage extends BasePage
{
    public CheckoutCompletePage(WebDriver driver) 
    {
        super(driver); 
    }
    

    @FindBy(xpath= "//button[text()='Back Home']")
    private WebElement backToHomeButton;
    
    public ProductPage clickBackToHomeButton() 
    {
        backToHomeButton.click();
        return new ProductPage(driver);
    }  
    
    public boolean isOnHomePage()
    {
        return getPageTitle().contains("Products");
    }

    public boolean isCartBadgeEmpty()
    {
        return driver.findElements(By.cssSelector(".shopping_cart_badge")).isEmpty();
    }

    public String getSuccessMessage()
    {
        return driver.findElement(By.xpath("//h2[class='complete-header']")).getText();
    }

}
