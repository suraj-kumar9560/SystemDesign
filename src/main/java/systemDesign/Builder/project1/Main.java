package systemDesign.Builder.project1;

public class Main {
    public static void main(String[] args) {
        HttpRequest req = new HttpRequest.Builder("https://api.example.com")
                .method("Put")
                .addHeader("Authorization","Bearer token123")
                .addHeader("Content-type","Application/json")
                .body(" {\"name\": \"Suraj\"}")
                .build();
        System.out.println(req);
    }
}
