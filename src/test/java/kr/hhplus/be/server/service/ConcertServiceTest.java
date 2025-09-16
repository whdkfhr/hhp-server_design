package kr.hhplus.be.server.service;

import kr.hhplus.be.server.domain.Concert;
import kr.hhplus.be.server.repository.ConcertRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.ConnectException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

// layered
@ExtendWith(MockitoExtension.class)
class ConcertServiceTest {
    @Mock
    private ConcertRepository concertRepository;

    @InjectMocks
    private ConcertService concertService;

    @Test
    void getConcertId_success() {
        Concert concert = new Concert(1, "Summer Concert 2025");
        when(concertRepository.findById(1)).thenReturn(Optional.of(concert));

        Optional<Concert> result = concertService.getConcertById(1);
        assertEquals("Summer Concert 2025", result.get().getName());
    }

    @Test
    void getConcertId_notFound() {
        when(concertRepository.findById(999)).thenReturn(Optional.empty());

        Optional<Concert> result = concertService.getConcertById(999);
        assertEquals(Optional.empty(), result);
    }
}