package kr.hhplus.be.server.service;

import kr.hhplus.be.server.domain.Concert;
import kr.hhplus.be.server.repository.ConcertRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

// layered
@Service
public class ConcertService {
    private final ConcertRepository concertRepository;

    public ConcertService(ConcertRepository concertRepository) {
        this.concertRepository = concertRepository;
    }

    public Optional<Concert> getConcertById(int concertId) {
        return concertRepository.findById(concertId);
    }
}
