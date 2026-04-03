package AMS;

public class Passenger extends PaxInfo {
    //name, age, AccountDetails(balance, cardNumber) 
    private String name;
    public void setName(String name){
        this.name=name;
    }
    public void updateCardDets(double balance,String card){
        Account a=new Account(balance,card);
        h.put(this,a);
    }
}
