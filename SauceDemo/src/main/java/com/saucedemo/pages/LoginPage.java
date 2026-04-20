package com.saucedemo.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class LoginPage 
{

 
    WebDriver driver;

    public LoginPage(WebDriver driver) 
    {
        this.driver = driver;
        PageFactory.initElements(driver, this); 
    }

    @FindBy(id = "user-name")
    private WebElement txtUsername;

    @FindBy(id = "password")
    private WebElement txtPassword;

    @FindBy(id = "login-button")
    private WebElement btnLogin;

    @FindBy(css= "h3[data-test='error']")
    private WebElement ErrorMessage;

    @FindBy(css="inventory_item_img")
    private WebElement firstImage;

    
    public void enterUsername(String user) {
        txtUsername.sendKeys(user);
    }

    public void enterPassword(String pass) {
        txtPassword.sendKeys(pass);
    }

    public void clickLogin() {
        btnLogin.click();
    }

    public void loginToApplication(String user, String pass) 
    {
        enterUsername(user);
        enterPassword(pass);
        clickLogin();
    }

    
    public String getErrorMessage() 
    {
        return ErrorMessage.getText();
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