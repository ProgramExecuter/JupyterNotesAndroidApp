package com.amitsinghrana.dsarevisionnotes.data.mapper

import com.amitsinghrana.dsarevisionnotes.data.remote.dto.ProblemStatsDto
import com.amitsinghrana.dsarevisionnotes.domain.model.ProblemStats

fun ProblemStatsDto.toDomain(): ProblemStats {
    val easyCount = easy ?: 0
    val mediumCount = medium ?: 0
    val hardCount = hard ?: 0
    return ProblemStats(
        easy = easyCount,
        medium = mediumCount,
        hard = hardCount,
        total = total ?: (easyCount + mediumCount + hardCount)
    )
}
