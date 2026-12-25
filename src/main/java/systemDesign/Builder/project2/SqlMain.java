package systemDesign.Builder.project2;

public class SqlMain {
    public static void main(String[] args) {
        SqlQuery query1 = new SqlQuery.Builder("users")
                .select("name", "email")
                .where("age > 18")
                .where("active = true")
                .orderBy("name","ASC")
                .limit(10)
                .build();

        System.out.println(query1.toSql());
    }
}
