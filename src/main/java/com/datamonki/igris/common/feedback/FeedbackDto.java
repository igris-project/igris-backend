package com.datamonki.igris.common.feedback;

import java.util.List;

public record FeedbackDto(
    String descricao, 
    List<Integer> categoriaIds
) { 
}