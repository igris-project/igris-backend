package com.datamonki.igris.common.feedback;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public interface FeedbackService {

    List<Feedback> getAll();

    Feedback createFeedback(Feedback feedback);

    Feedback updateFeedback(Feedback feedback);

    Feedback deleteFeedback(Integer idFeedback);

}
