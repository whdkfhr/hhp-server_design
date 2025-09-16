package kr.hhplus.be.server.repository;

import kr.hhplus.be.server.domain.Concert;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// layerd
@Repository
public class ConcertRepository {
    private final Map<Integer, Concert> concerts = new HashMap<>();

    public ConcertRepository() {
        concerts.put(1, new Concert(1, "Summer Concert 2025"));
    }

    public Optional<Concert> findById(int concertId) {
        return Optional.ofNullable(concerts.get(concertId));
    }
}
