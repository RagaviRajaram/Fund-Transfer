package com.example;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

public class ExampleTest {

    @Test
    void makerCheckerTransferFlow() {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(false)
            );

            BrowserContext context = browser.newContext();
            Page page = context.newPage();

            // Open application
            page.navigate("http://localhost:8090/makerchecker/");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Maker 1")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Beneficiary")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("User Id")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("User Id")).fill("beneficiary_maker");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Name").setExact(true)).dblclick();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Name").setExact(true)).fill("Priya");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Ok")).click();
            browser.close();
        }
    }
}