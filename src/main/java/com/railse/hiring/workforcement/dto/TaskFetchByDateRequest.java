package com.railse.hiring.workforcement.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class TaskFetchByDateRequest {
    private LocalDate start_date;
    private LocalDate end_date;
    private List<Long> assignee_ids;
}


