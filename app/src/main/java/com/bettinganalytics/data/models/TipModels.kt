package com.bettinganalytics.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

// API Response Models
data class TipResponse(
    @SerializedName("tip")
    val tip: TipData,
    @SerializedName("match")
    val match: MatchData,
    @SerializedName("homeTeam")
    val homeTeam: TeamData,
    @SerializedName("awayTeam")
    val awayTeam: TeamData,
    @SerializedName("league")
    val league: LeagueData
)

data class TipData(
    @SerializedName("id")
    val id: Int,
    @SerializedName("matchId")
    val matchId: Int,
    @SerializedName("predictionId")
    val predictionId: Int,
    @SerializedName("tipType")
    val tipType: String,
    @SerializedName("predictedProb")
    val predictedProb: Double,
    @SerializedName("bookmakersOdd")
    val bookmakersOdd: Double,
    @SerializedName("impliedProb")
    val impliedProb: Double,
    @SerializedName("expectedValue")
    val expectedValue: Double,
    @SerializedName("kellyCriterion")
    val kellyCriterion: Double,
    @SerializedName("riskLevel")
    val riskLevel: String,
    @SerializedName("confidence")
    val confidence: Int,
    @SerializedName("reasoning")
    val reasoning: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("createdAt")
    val createdAt: String,
    @SerializedName("updatedAt")
    val updatedAt: String
)

data class MatchData(
    @SerializedName("id")
    val id: Int,
    @SerializedName("leagueId")
    val leagueId: Int,
    @SerializedName("homeTeamId")
    val homeTeamId: Int,
    @SerializedName("awayTeamId")
    val awayTeamId: Int,
    @SerializedName("matchDate")
    val matchDate: String,
    @SerializedName("status")
    val status: String
)

data class TeamData(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("country")
    val country: String
)

data class LeagueData(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("country")
    val country: String,
    @SerializedName("season")
    val season: String
)

data class PerformanceStats(
    @SerializedName("totalTips")
    val totalTips: Int,
    @SerializedName("wonTips")
    val wonTips: Int,
    @SerializedName("lostTips")
    val lostTips: Int,
    @SerializedName("winRate")
    val winRate: Double,
    @SerializedName("roi")
    val roi: Double
)

// Database Models
@Entity(tableName = "tips")
data class TipEntity(
    @PrimaryKey
    val id: Int,
    val matchId: Int,
    val predictionId: Int,
    val tipType: String,
    val predictedProb: Double,
    val bookmakersOdd: Double,
    val impliedProb: Double,
    val expectedValue: Double,
    val kellyCriterion: Double,
    val riskLevel: String,
    val confidence: Int,
    val reasoning: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String,
    val homeTeamName: String,
    val awayTeamName: String,
    val leagueName: String,
    val matchDate: String,
    val syncedAt: Long = System.currentTimeMillis()
)

// UI Models
data class TipUIModel(
    val id: Int,
    val homeTeam: String,
    val awayTeam: String,
    val league: String,
    val tipType: String,
    val predictedProb: Double,
    val bookmakersOdd: Double,
    val expectedValue: Double,
    val kellyCriterion: Double,
    val confidence: Int,
    val reasoning: String,
    val status: String,
    val matchDate: String,
    val riskLevel: String
)

fun TipResponse.toUIModel(): TipUIModel {
    return TipUIModel(
        id = tip.id,
        homeTeam = homeTeam.name,
        awayTeam = awayTeam.name,
        league = league.name,
        tipType = tip.tipType,
        predictedProb = tip.predictedProb,
        bookmakersOdd = tip.bookmakersOdd,
        expectedValue = tip.expectedValue,
        kellyCriterion = tip.kellyCriterion,
        confidence = tip.confidence,
        reasoning = tip.reasoning,
        status = tip.status,
        matchDate = match.matchDate,
        riskLevel = tip.riskLevel
    )
}

fun TipResponse.toEntity(): TipEntity {
    return TipEntity(
        id = tip.id,
        matchId = tip.matchId,
        predictionId = tip.predictionId,
        tipType = tip.tipType,
        predictedProb = tip.predictedProb,
        bookmakersOdd = tip.bookmakersOdd,
        impliedProb = tip.impliedProb,
        expectedValue = tip.expectedValue,
        kellyCriterion = tip.kellyCriterion,
        riskLevel = tip.riskLevel,
        confidence = tip.confidence,
        reasoning = tip.reasoning,
        status = tip.status,
        createdAt = tip.createdAt,
        updatedAt = tip.updatedAt,
        homeTeamName = homeTeam.name,
        awayTeamName = awayTeam.name,
        leagueName = league.name,
        matchDate = match.matchDate
    )
}

fun TipEntity.toUIModel(): TipUIModel {
    return TipUIModel(
        id = id,
        homeTeam = homeTeamName,
        awayTeam = awayTeamName,
        league = leagueName,
        tipType = tipType,
        predictedProb = predictedProb,
        bookmakersOdd = bookmakersOdd,
        expectedValue = expectedValue,
        kellyCriterion = kellyCriterion,
        confidence = confidence,
        reasoning = reasoning,
        status = status,
        matchDate = matchDate,
        riskLevel = riskLevel
    )
}
