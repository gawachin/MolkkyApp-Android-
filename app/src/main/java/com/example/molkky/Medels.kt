package com.example.molkky

import java.util.UUID

// 画面遷移のパス（iOSのNaviPathに相当）
enum class NaviPath {
    Select, Teamcount, Team, Teamsetting, Teamgame, Teamresult,
    Solo, Solosetting, Sologame, Soloresult, Log, Manage
}

// 共通：得点とファウルの記録
data class ResultTotalFoul(
    val id: UUID = UUID.randomUUID(),
    var result: Int,
    var total: Int,
    var foul: Int
)

// 個人戦：プレイヤーデータ
data class SoloList(
    val id: UUID = UUID.randomUUID(),
    var name: String,
    var isChoice: Boolean = false,
    var resulttotalfoul: MutableList<ResultTotalFoul> = mutableListOf(ResultTotalFoul(result = 0, total = 0, foul = 0)),
    var order: Int = 0,
    var lastPoint: Int = 0,
    var setresult: MutableList<Int> = mutableListOf(),
    var win: Int = 0,
    var winone: Int = 0,
    var pitching: Int = 0,
    var sum: Int = 0,
    var zero: Int = 0
)

// チーム戦：メンバーデータ
data class Members(
    val id: UUID = UUID.randomUUID(),
    var name: String = "",
    var win: Int = 0,
    var winone: Int = 0,
    var pitching: Int = 0,
    var sum: Int = 0,
    var zero: Int = 0
)

// チーム戦：チームデータ
data class TeamList(
    val id: UUID = UUID.randomUUID(),
    var team: String,
    var isChoice: Boolean = false,
    var members: MutableList<Members>,
    var resulttotalfoul: MutableList<ResultTotalFoul> = mutableListOf(ResultTotalFoul(result = 0, total = 0, foul = 0)),
    var order: Int = 0,
    var lastPoint: Int = 0,
    var setresult: MutableList<Int> = mutableListOf()
)

// 履歴・統計データ
data class LogList(
    val id: UUID = UUID.randomUUID(),
    var player: String,
    var playlog: Int,
    var win: Int,
    var winone: Int,
    var pitching: Int,
    var sum: Int,
    var zero: Int
)