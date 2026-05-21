package com.ems.dto;

import lombok.Data;
import java.util.List;

@Data
public class DeleteDTO {
    private List<Long> ids;
}
