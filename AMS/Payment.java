package AMS;
import java.util.*;
public class Payment extends PaxInfo {
    private double amount;
    private Passenger pax;
  

    public Payment(Passenger pax){
        this.pax=pax;
    }
    public boolean deduct(){

        Account a = h.get(pax);
        if(a.getBalance()<amount){
            return false;
        }
        a.setBalance(a.getBalance()-amount);
        return true;
    }
    public void setAmount(double val){
        this.amount=val;
    }

}
