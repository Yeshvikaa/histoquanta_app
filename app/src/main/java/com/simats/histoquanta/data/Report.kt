package com.simats.histoquanta.data

// ---------- Report models ----------
data class Report(
    val patientId: String = "",
    val patientName: String? = null,       // NEW: patient name
    val patientAge: String? = null,        // NEW: age
    val patientGender: String? = null,     // NEW: gender
    val consultedDoctor: String? = null,   // NEW: doctor
    val breast: Breast? = null,
    val git: GIT? = null,
    val Thyroid: Thyroid? = null,
    val softTissue: SoftTissue? = null,
    val HeadNeck: HeadNeck? = null,
    val Lungs: Lungs? = null,
    val doctorId: String? = null
)

// ─── BREAST ───────────────────────────────────────────────────────
data class Breast(
    val er: ER? = null,
    val pr: PR? = null,
    val her2: HER2? = null,
    val ki67: Ki67? = null
)

data class ER(
    val allredScore: AllredScore? = null,
    val hScore: HScore? = null
)

data class PR(
    val allredScore: AllredScore? = null,
    val hScore: HScore? = null
)

data class AllredScore(
    val proportionScore: Int? = null,  // 0-5
    val intensityScore: Int? = null,   // 0-3
    val totalScore: Int? = null ,// 0-8
    val result: String?=null
)

data class HScore(
    val weakScore: Int? = null,        // % cells weak
    val moderateScore: Int? = null,    // % cells moderate
    val strongScore: Int? = null   ,    // % cells strong
    val totalScore: Int? = null,       // % cells total
    val result: String? = null
)

data class HER2(
    val staining: String? = null,      // e.g., "3+ positive"
    val result: String? = null         // e.g., "HER2 amplified"
)

data class Ki67(
    val range: String? = null,         // e.g., ">=5%"
    val result: String? = null         // e.g., "High proliferative index"
)

// ─── GIT ──────────────────────────────────────────────────────────
data class GIT(
    val adenocarcinoma: Adenocarcinoma? = null,
    val net: NET? = null,
    val gist: GIST? = null
)

data class Adenocarcinoma(
    val her2Surgical: HER2? = null,
    val her2Biopsy: HER2? = null
)

data class NET(
    val range: String? = null,
    val result: String? = null
)

data class GIST(
    val ki67: Ki67? = null,
    val kit: Kit? = null
)

data class Kit(
    val stainingPattern: String? = null,
    val result: String? = null
)

// ─── Thyroid ──────────────────────────────────────────────────────
data class Thyroid(
    val ki67: Ki67? = null
)

// ─── SOFT TISSUE ──────────────────────────────────────────────────
data class SoftTissue(
    val ki67: Ki67? = null
)

// ─── HEAD & NECK ──────────────────────────────────────────────────
data class HeadNeck(
    val p16: Ki67? = null,
    val her2: HER2? = null
)

// ─── Lungs ────────────────────────────────────────────────────────
data class Lungs(
    val staining: String? = null,
    val result: String? = null
)
