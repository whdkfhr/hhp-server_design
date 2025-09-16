package kr.hhplus.be.server.controller;

import kr.hhplus.be.server.domain.Concert;
import kr.hhplus.be.server.service.ConcertService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

// layered
@Controller
@RequestMapping("/api/v1/concerts")
public class ConcertController {
    private final ConcertService concertService;

    public ConcertController(ConcertService concertService) {
        this.concertService = concertService;
    }

    @GetMapping("/{concertId}")
    public ResponseEntity<Concert> getConcert(@PathVariable int concertId) {
        return concertService.getConcertById(concertId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
