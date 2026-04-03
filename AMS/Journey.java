package AMS;

public class Journey {
    private String source;
    private String destination;
    private String startDtTm;
    private String endDtTm;
    private int duration;
    public void setS(String s){
        this.source=s;
    }
    public String getS(){
        return this.source;
    }
    public String getDest(){
        return this.destination;
    }
}
