package io.juiceshop.qa.core.report;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;

import java.io.ByteArrayInputStream;

public final class AllureAttachments {

    private AllureAttachments() {
    }

    public static void screenshot(String name, byte[] png) {
        Allure.attachment(name, "image/png", new ByteArrayInputStream(png),
                AttachmentOptions.withFileExtension("png"));
    }

    public static void text(String name, String content) {
        if (content != null && !content.isBlank()) {
            Allure.attachment(name, "text/plain", content);
        }
    }

    public static void html(String name, String content) {
        if (content != null && !content.isBlank()) {
            Allure.attachment(name, "text/html", content);
        }
    }
}
