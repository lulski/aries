package com.lulski.aries.agentic.boardgamebuddy;

import com.lulski.aries.agentic.Answer;
import com.lulski.aries.agentic.Question;

public interface BoardGameService {

    Answer askQuestion(Question question);
}
