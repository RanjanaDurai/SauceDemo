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

    // @FindBy(className = "oxd-alert-content-text")
    // private WebElement lblErrorMessage;

    
    public void enterUsername(String user) {
        txtUsername.sendKeys(user);
    }

    public void enterPassword(String pass) {
        txtPassword.sendKeys(pass);
    }

    public void clickLogin() {
        btnLogin.click();
    }

    // A helper method to perform the whole login in one go
    public void loginToApplication(String user, String pass) 
    {
        enterUsername(user);
        enterPassword(pass);
        clickLogin();
    }

    // public String getErrorMessage() {
    //     try {
    //         return lblErrorMessage.getText();
    //     } catch (Exception e) {
    //         return "No error message found";
    //     }
    // }
}