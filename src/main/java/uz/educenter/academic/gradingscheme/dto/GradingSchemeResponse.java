package uz.educenter.academic.gradingscheme.dto;

import com.fasterxml.jackson.databind.JsonNode;
import uz.educenter.academic.gradingscheme.entity.GradingSchemeCode;

import java.util.UUID;

public record GradingSchemeResponse(UUID id, GradingSchemeCode code, String name, JsonNode config) {
}
