package com.example.data

import com.example.model.Competition
import com.example.model.CompetitionCategory
import com.example.model.Stadium
import com.example.model.Team

object CricketCatalog {
    val internationalTeams: List<Team> = InternationalCatalog.teams
    val premierLeagueTeams: List<Team> = PremierLeagueCatalog.teams
    val allTeams: List<Team> = internationalTeams + premierLeagueTeams

    val stadiums: List<Stadium> = StadiumAndTrophyCatalog.worldStadiums
    val competitions: List<Competition> = StadiumAndTrophyCatalog.competitions

    fun teamById(id: String): Team = allTeams.firstOrNull { it.id == id } ?: internationalTeams.first()

    fun stadiumById(id: String): Stadium = StadiumAndTrophyCatalog.stadiumById(id)

    fun competitionById(id: String): Competition? = competitions.firstOrNull { it.id == id }

    fun teamsForCompetition(competition: Competition): List<Team> =
        competition.teamIds.mapNotNull { id -> allTeams.firstOrNull { it.id == id } }

    fun competitionsByCategory(category: CompetitionCategory): List<Competition> =
        competitions.filter { it.category == category }
}
