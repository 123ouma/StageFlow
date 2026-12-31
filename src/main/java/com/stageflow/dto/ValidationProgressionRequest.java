package com.stageflow.dto;
import jakarta.validation.constraints.NotNull;
public record ValidationProgressionRequest(@NotNull Boolean validee) {}
