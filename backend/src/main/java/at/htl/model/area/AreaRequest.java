package at.htl.model.area;

import jakarta.validation.constraints.NotBlank;

public record AreaRequest(
        @NotBlank String name,
        Boolean smokingAllowed
) {}
