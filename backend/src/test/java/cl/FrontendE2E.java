package cl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FrontendE2E {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    void verificarBloqueoInvitado() {
        driver.get("http://localhost:4200");

        WebElement botonDescarga = wait.until(
            ExpectedConditions.elementToBeClickable(By.cssSelector(".btn-download"))
        );
        botonDescarga.click();

        WebElement modalSwal = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".swal2-popup"))
        );

        assertTrue(modalSwal.isDisplayed(), "El modal de SweetAlert2 deberia mostrarse al invitado.");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}