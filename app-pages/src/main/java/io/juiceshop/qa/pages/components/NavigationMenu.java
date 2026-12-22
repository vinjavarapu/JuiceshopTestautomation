package io.juiceshop.qa.pages.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Sidenav/burger navigation menu. */
public class NavigationMenu {

    private static final By MENU_ITEM = By.cssSelector("a[routerLink], a[href*='/#']");
    private static final By BURGER_BUTTON = By.cssSelector("button[aria-label*='Menu'], button[mat-icon-button]");

    private final WebElement root;

    public NavigationMenu(WebElement root) {
        this.root = root;
    }

    public void clickMenuItem(String label) {
        root.findElements(MENU_ITEM).stream()
                .filter(item -> item.getText().equalsIgnoreCase(label))
                .findFirst()
                .ifPresent(WebElement::click);
    }

    public boolean isMenuItemVisible(String label) {
        return root.findElements(MENU_ITEM).stream()
                .anyMatch(item -> item.getText().equalsIgnoreCase(label) && item.isDisplayed());
    }

    public void openMenu() {
        try {
            WebElement burger = root.findElement(BURGER_BUTTON);
            if (burger.isDisplayed()) {
                burger.click();
            }
        } catch (Exception ignored) {
        }
    }
}
