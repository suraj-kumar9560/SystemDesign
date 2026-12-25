package systemDesign.prototype.email;

import java.util.List;

public class EmailSystem {
    public static void main(String[] args) {
        RecipientList baseRecipients = new RecipientList(
                List.of("all@company.com"),
                List.of("archive@company.com"));

        EmailTemplate baseTemplate = new EmailTemplate(
                "Company Newsletter", "Monthly updates from the team...", baseRecipients);

        EmailTemplate marketingEmail = baseTemplate.clone();
        marketingEmail.setSubject("Marketing Newsletter");
        marketingEmail.getRecipients().addTo("marketing@company.com");

        EmailTemplate engineeringEmail = baseTemplate.clone();
        engineeringEmail.setSubject("Engineering Newsletter");
        engineeringEmail.getRecipients().addTo("eng-team@company.com");

        EmailTemplate hrEmail = baseTemplate.clone();
        hrEmail.setSubject("HR Newsletter");
        hrEmail.getRecipients().addTo("hr@company.com");
        hrEmail.getRecipients().addCc("ceo@company.com");

        marketingEmail.print();
        engineeringEmail.print();
        hrEmail.print();

        System.out.println("\nBase template unchanged:");
        baseTemplate.print();
    }
}
