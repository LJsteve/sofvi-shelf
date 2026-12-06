package com.sofvishelf.model

import kotlinx.serialization.Serializable

/** 状態（所持／予約中／欲しい）。値は openapi.yaml の ItemStatus と一致させる。 */
@Serializable
enum class ItemStatus {
    OWNED,
    RESERVED,
    WANTED,
}
