package com.saucedemo.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import com.saucedemo.base.BasePage;

public class LoginPage extends BasePage
{
    public LoginPage(WebDriver driver) 
    {
        super(driver);
    }
    @FindBy(id = "user-name")
    private WebElement txtUsername;

    @FindBy(id = "password")
    private WebElement txtPassword;

    @FindBy(id = "login-button")
    private WebElement btnLogin;

    @FindBy(css="inventory_item_img")
    private WebElement firstImage;

    
    private void enterUsername(String user) {
        txtUsername.sendKeys(user);
    }

    private void enterPassword(String pass) {
        txtPassword.sendKeys(pass);
    }

    private void clickLogin() 
    {
         btnLogin.click();
    }

    public ProductPage loginToApplication(String user, String pass) 
    {
        enterUsername(user);
        enterPassword(pass);
        clickLogin();
        return new ProductPage(this.driver);
    }

    public boolean isInventoryDisplayed() 
    {
        return firstImage.isDisplayed();
    }

    public String getFirstProductImageSrc() 
    {
        return firstImage.getAttribute("src");
    }
}