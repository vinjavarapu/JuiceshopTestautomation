package io.juiceshop.qa.core.browser;

/** Standard viewport sizes for responsive testing. */
public enum Viewports {
    DESKTOP_1920("1920x1080", 1920, 1080),
    DESKTOP_1440("1440x900", 1440, 900),
    TABLET("768x1024", 768, 1024),
    MOBILE("375x667", 375, 667);

    private final String label;
    public final int width;
    public final int height;

    Viewports(String label, int width, int height) {
        this.label = label;
        this.width = width;
        this.height = height;
    }

    public String getLabel() {
        return label;
    }
}
