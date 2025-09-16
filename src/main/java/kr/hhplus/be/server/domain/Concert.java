package kr.hhplus.be.server.domain;

// layered
public class Concert {
    private int concertId;
    private String name;

    // constructor
    public Concert(int concertId, String name) {
        this.concertId = concertId;
        this.name = name;
    }

    // getter
    public int getConcertId() {return concertId;}
    public String getName() {return name;}
}
