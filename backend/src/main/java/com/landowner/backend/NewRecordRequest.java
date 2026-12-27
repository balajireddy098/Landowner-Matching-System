package com.landowner.backend;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewRecordRequest(

    @NotBlank
    @Size(max = 20)
    String record_id,

    @NotBlank
    @Size(max = 150)
    String owner_name,

    @NotBlank
    @Size(max = 150)
    String father_name,

    @NotBlank
    @Size(max = 150)
    String village

) {}