package com.datamonki.igris.common.feedback.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.common.feedback.Feedback;
import com.datamonki.igris.common.feedback.FeedbackRepository;
import com.datamonki.igris.common.feedback.FeedbackService;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Override
    public List<Feedback> getAll() {
        return feedbackRepository.findAll();
    }
}
