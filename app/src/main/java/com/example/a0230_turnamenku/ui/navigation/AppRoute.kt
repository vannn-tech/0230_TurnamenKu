package com.example.a0230_turnamenku.ui.navigation

/** Seluruh rute aplikasi dalam satu enum (REQ-NAV-1). Argumen dikirim lewat argumen rute. */
enum class AppRoute(val pattern: String) {
    LOGIN("login"),
    REGISTER("register"),
    HOME("home"),
    PROFIL("profil"),
    TURNAMEN_FORM("turnamen_form?id={id}"),
    TURNAMEN_DETAIL("turnamen/{id}"),
    TIM_FORM("tim_form/{turnamenId}?id={id}"),
    TIM_DETAIL("tim/{id}"),
    PEMAIN_FORM("pemain_form/{timId}?id={id}"),
    PERTANDINGAN_FORM("pertandingan_form/{turnamenId}?id={id}"),
}

const val ARG_ID = "id"
const val ARG_TURNAMEN_ID = "turnamenId"
const val ARG_TIM_ID = "timId"
const val NO_ID = -1

fun turnamenForm(id: Int? = null) = "turnamen_form?id=${id ?: NO_ID}"
fun turnamenDetail(id: Int) = "turnamen/$id"
fun timForm(turnamenId: Int, id: Int? = null) = "tim_form/$turnamenId?id=${id ?: NO_ID}"
fun timDetail(id: Int) = "tim/$id"
fun pemainForm(timId: Int, id: Int? = null) = "pemain_form/$timId?id=${id ?: NO_ID}"
fun pertandinganForm(turnamenId: Int, id: Int? = null) = "pertandingan_form/$turnamenId?id=${id ?: NO_ID}"
