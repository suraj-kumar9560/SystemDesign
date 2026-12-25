package systemDesign.prototype.email;

import java.util.ArrayList;
import java.util.List;

public class RecipientList {
    private List<String> to;
    private List<String> cc;

    public RecipientList(List<String> to, List<String> cc){
        this.to = new ArrayList<>(to);
        this.cc = new ArrayList<>(cc);
    }

    public RecipientList deepCopy(){
        return new RecipientList(new ArrayList<>(to),new ArrayList<>(cc));
    }
    public void addTo(String email){
        to.add(email);
    }
    public void addCc(String email){
        cc.add(email);
    }

    @Override
    public String toString() {
        return "{to= "+ to +", cc="+ cc+ "}";
    }
}
