package systemDesign.Projects.SmartVendingMachine.model;

public class Product {
    private  final String productId;
    private  final String name;
    private  final int price;

    public Product(String productId , String name, int price){
        if(productId == null || productId.isBlank()){
            System.out.println("Product id cannot be empty");
            throw new IllegalArgumentException("Product Id cannot be empty");
        }
        if(name == null || name.isBlank()){
            System.out.println("ProductName cannot be empty");
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        if(price<=0){
            System.out.println("price cannot be less than or Equal to 0");
            throw new IllegalArgumentException("Product price must be positive");
        }
        this.productId = productId;
        this.name = name;
        this.price = price;
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    @Override
    public String toString(){
        return  name + "- INR "+ price;
    }
}
