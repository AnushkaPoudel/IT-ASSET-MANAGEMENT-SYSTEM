package org.app.itassetmanagementsystem.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ManagerDecisionRequestDTO {

    @Size(max = 500,
            message = "Manager comments cannot exceed 500 characters.")
    private String managerComments;

}