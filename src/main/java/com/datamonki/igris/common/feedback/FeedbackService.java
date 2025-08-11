package com.datamonki.igris.common.feedback;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public interface FeedbackService {

    List<Feedback> getAll();

    Feedback getFeedbackById(Integer idFeedback);

    Feedback create(FeedbackDto feedback);

    Feedback update(Integer idFeedback, FeedbackDto feedback);

    Feedback delete(Integer idFeedback);

}
