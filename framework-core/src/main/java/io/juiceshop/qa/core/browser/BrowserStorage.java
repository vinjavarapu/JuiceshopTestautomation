package io.juiceshop.qa.core.browser;

import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/** Browser storage API: localStorage, sessionStorage, cookies. */
public class BrowserStorage {

    private final WebDriver driver;
    private final JavascriptExecutor js;

    public BrowserStorage(WebDriver driver) {
        this.driver = driver;
        this.js = (JavascriptExecutor) driver;
    }

    public void setLocalStorage(String key, String value) {
        js.executeScript("localStorage.setItem(arguments[0], arguments[1]);", key, value);
    }

    public String getLocalStorage(String key) {
        return (String) js.executeScript("return localStorage.getItem(arguments[0]);", key);
    }

    public void removeLocalStorage(String key) {
        js.executeScript("localStorage.removeItem(arguments[0]);", key);
    }

    public void clearLocalStorage() {
        js.executeScript("localStorage.clear();");
    }

    public void setSessionStorage(String key, String value) {
        js.executeScript("sessionStorage.setItem(arguments[0], arguments[1]);", key, value);
    }

    public String getSessionStorage(String key) {
        return (String) js.executeScript("return sessionStorage.getItem(arguments[0]);", key);
    }

    public void removeSessionStorage(String key) {
        js.executeScript("sessionStorage.removeItem(arguments[0]);", key);
    }

    public void clearSessionStorage() {
        js.executeScript("sessionStorage.clear();");
    }

    public void setCookie(String name, String value) {
        driver.manage().addCookie(new Cookie(name, value));
    }

    public String getCookie(String name) {
        Cookie cookie = driver.manage().getCookieNamed(name);
        return cookie == null ? null : cookie.getValue();
    }

    public void removeCookie(String name) {
        Cookie toDelete = new Cookie.Builder(name, "").build();
        driver.manage().deleteCookie(toDelete);
    }

    public void clearAllCookies() {
        driver.manage().deleteAllCookies();
    }

    public void clearAllStorage() {
        clearLocalStorage();
        clearSessionStorage();
        clearAllCookies();
    }

    public int getCookieCount() {
        return driver.manage().getCookies().size();
    }
}
