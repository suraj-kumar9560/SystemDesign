package systemDesign.prototype.email;

public class EmailTemplate {
    private String subject;
    private String body;
    private RecipientList recipientList;

    public EmailTemplate(String subject, String body, RecipientList recipientList){
        this.subject = subject;
        this.body = body;
        this.recipientList = recipientList;
    }
    public EmailTemplate clone(){
        return new EmailTemplate(subject,body,recipientList.deepCopy());
    }
    public void setSubject(String subject){
        this.subject = subject;
    }
    public RecipientList getRecipients() { return recipientList; }
    public void print(){
        System.out.println("Email: "+ subject + "| Recipients: "+recipientList);
    }


}
