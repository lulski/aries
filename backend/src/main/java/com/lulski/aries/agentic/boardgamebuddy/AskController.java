package com.lulski.aries.agentic.boardgamebuddy;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.lulski.aries.agentic.Answer;
import com.lulski.aries.agentic.Question;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
public class AskController {

    public static final String PATH_ASK = "/agentic/ask";

    private final BoardGameService boardGameService;

    public AskController(BoardGameService boardGameService) {
        this.boardGameService = boardGameService;
    }

    /**
     * The Spring AI ChatClient call is blocking, so it runs on the
     * bounded-elastic scheduler rather than a Netty event-loop thread.
     */
    @PostMapping(path = PATH_ASK, produces = "application/json")
    public Mono<Answer> ask(@RequestBody Question question) {
        return Mono.fromCallable(() -> boardGameService.askQuestion(question))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(AnswerNotRelevantException.class,
                        e -> Mono.just(new Answer("cannot answer that question")));
    }
}
