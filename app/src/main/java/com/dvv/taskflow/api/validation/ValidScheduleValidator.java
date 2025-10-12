package com.dvv.taskflow.api.validation;

import com.dvv.taskflow.api.dto.TaskDefinitionDto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidScheduleValidator implements ConstraintValidator<ValidSchedule, TaskDefinitionDto>{

    @Override
    public boolean isValid(TaskDefinitionDto value, ConstraintValidatorContext context) {
        boolean hasCron = value.cronExpr() != null && !value.cronExpr().isBlank();
        boolean hasFixedRate = value.fixedRateMs() != null && value.fixedRateMs() > 0;
        return hasCron ^ hasFixedRate; // XOR: true if only one is set
    }

}
