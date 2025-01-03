package com.futuredyme.Dto;

import java.util.List;

public record TemplateProgress(List<String> templatesLoaded, List<String> templatesQueued) {
}
