package AMS;
public enum Type {
    REGIONAL(100,200),
    MEDIUM_HAUL(200,500),
    LONG_HAUL(400,1000);
    private int pax;
    private int journ;
    private Type(int pax,int journ){
        this.pax=pax;
        this.journ=journ;
    }
    public int getPax(){
        return this.pax;
    }
    public int getJ(){
        return this.journ;
    }
}
