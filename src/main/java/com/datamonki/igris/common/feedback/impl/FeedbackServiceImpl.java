package com.datamonki.igris.common.feedback.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.common.feedback.Feedback;
import com.datamonki.igris.common.feedback.FeedbackDto;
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

    @Override
    public Feedback getFeedbackById(Integer idFeedback) {
        return feedbackRepository.findById(idFeedback)
                .orElseThrow(() -> new IllegalArgumentException("Feedback não encontrado"));
    }

    @Override
    public Feedback create(FeedbackDto feedbackDto) {

        Feedback feedback = new Feedback();
        feedback.setMensagem(feedbackDto.mensagem());
        feedback.setTipo(feedbackDto.tipo());
        feedbackRepository.save(feedback);
        return feedback;
    }

    @Override
    public Feedback update(Integer idFeedback, FeedbackDto feedbackDto) {
        Feedback feedback = new Feedback();
        feedback.setIdFeedback(idFeedback); 
        feedback.setMensagem(feedbackDto.mensagem());
        feedback.setTipo(feedbackDto.tipo());

        feedbackRepository.save(feedback);
        return feedback;
    }

    @Override
    public Feedback delete(Integer idFeedback) {
        Feedback feedback = feedbackRepository.findById(idFeedback)
                .orElseThrow(() -> new IllegalArgumentException("Feedback não encontrado"));
        feedbackRepository.delete(feedback);
        return feedback;
    }
}
