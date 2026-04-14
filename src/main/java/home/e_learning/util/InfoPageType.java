package home.e_learning.util;

public enum InfoPageType {

    ABOUT("About Us",
            "<p>We are a modern E-Learning Platform designed to make education accessible worldwide.</p>" +
                    "<p>Our mission is to provide high-quality courses with interactive learning experiences.</p>"),

    CONTACT("Contact Us",
            "<p>Email: support@elearning.com</p>" +
                    "<p>Phone: +38 000 000 0000</p>"),

    PRIVACY("Privacy Policy",
            "<p>We respect your privacy and protect your personal data.</p>" +
                    "<p>Your information is securely stored and never shared without consent.</p>"),

    TERMS("Terms of Use",
            "<p>By using this platform, you agree to our terms and conditions.</p>" +
                    "<p>All course materials are protected by copyright.</p>");

    private final String title;
    private final String content;

    InfoPageType(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }
}
