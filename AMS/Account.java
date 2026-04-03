package AMS;

public class Account {
    private double balance;
    private String creditcardNumber;
    public Account(double b,String c){
        this.balance=b;
        this.creditcardNumber=c;
    }
    public String mask(){
        return "****.****.****"+ creditcardNumber.substring(creditcardNumber.length()-4);
    }
    public double getBalance(){
        return balance;
    }
    public void setBalance(double balance){
        this.balance = balance;
    }
}
