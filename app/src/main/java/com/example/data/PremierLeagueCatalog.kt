package com.example.data

import com.example.model.BattingHand
import com.example.model.BowlingStyle
import com.example.model.Player
import com.example.model.PlayerRole
import com.example.model.Team

object PremierLeagueCatalog {

    private fun buildSquad(
        prefix: String,
        stars: List<Player>,
        homeNation: String,
    ): List<Player> {
        val fillers = listOf(
            makePlayer("${prefix}_f1", "Aryan Deshmukh", homeNation, PlayerRole.BATTER, 78, 22),
            makePlayer("${prefix}_f2", "Liam Henderson", "Australia", PlayerRole.ALL_ROUNDER, 79, 77, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("${prefix}_f3", "Zayd Al-Harbi", homeNation, PlayerRole.WICKET_KEEPER, 78, 12),
            makePlayer("${prefix}_f4", "Rohan Kulkarni", homeNation, PlayerRole.ALL_ROUNDER, 76, 78, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("${prefix}_f5", "Tariq Mahmood", homeNation, PlayerRole.BOWLER, 38, 82, bowlStyle = BowlingStyle.FAST),
            makePlayer("${prefix}_f6", "Callum Reid", "England", PlayerRole.BOWLER, 34, 83, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("${prefix}_f7", "Devansh Verma", homeNation, PlayerRole.BOWLER, 30, 81, bowlStyle = BowlingStyle.FAST),
        )
        return (stars + fillers).take(11)
    }

    val teams: List<Team> = listOf(
        // Indian Premier League (IPL) — 10 Franchises
        Team("ipl_mi", "Mumbai Indians", "MI", "India", "league_ipl", 0xFF1D4ED8, 0xFFFACC15, "wankhede", listOf(
            makePlayer("mi_1", "Rohit Sharma", "India", PlayerRole.BATTER, 92, 25, strikeRate = 142.0),
            makePlayer("mi_2", "Ryan Rickelton", "South Africa", PlayerRole.WICKET_KEEPER, 85, 10, BattingHand.LEFT),
            makePlayer("mi_3", "Suryakumar Yadav", "India", PlayerRole.BATTER, 92, 20, strikeRate = 167.0),
            makePlayer("mi_4", "Tilak Varma", "India", PlayerRole.BATTER, 87, 45, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("mi_5", "Hardik Pandya", "India", PlayerRole.ALL_ROUNDER, 86, 84, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("mi_6", "Naman Dhir", "India", PlayerRole.ALL_ROUNDER, 80, 68, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("mi_7", "Will Jacks", "England", PlayerRole.ALL_ROUNDER, 84, 74, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("mi_8", "Mitchell Santner", "New Zealand", PlayerRole.ALL_ROUNDER, 74, 86, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("mi_9", "Deepak Chahar", "India", PlayerRole.BOWLER, 48, 86, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("mi_10", "Trent Boult", "New Zealand", PlayerRole.BOWLER, 35, 92, bowlStyle = BowlingStyle.FAST),
            makePlayer("mi_11", "Jasprit Bumrah", "India", PlayerRole.BOWLER, 34, 96, bowlStyle = BowlingStyle.FAST),
        )),
        Team("ipl_csk", "Chennai Super Kings", "CSK", "India", "league_ipl", 0xFFFACC15, 0xFF1E40AF, "chepauk", listOf(
            makePlayer("csk_1", "Ruturaj Gaikwad", "India", PlayerRole.BATTER, 89, 15),
            makePlayer("csk_2", "Devon Conway", "New Zealand", PlayerRole.BATTER, 87, 10, BattingHand.LEFT),
            makePlayer("csk_3", "Rachin Ravindra", "New Zealand", PlayerRole.ALL_ROUNDER, 86, 75, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("csk_4", "Shivam Dube", "India", PlayerRole.ALL_ROUNDER, 86, 68, BattingHand.LEFT, BowlingStyle.MEDIUM_PACE, strikeRate = 158.0),
            makePlayer("csk_5", "Ravindra Jadeja", "India", PlayerRole.ALL_ROUNDER, 83, 88, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("csk_6", "MS Dhoni", "India", PlayerRole.WICKET_KEEPER, 85, 10, strikeRate = 152.0),
            makePlayer("csk_7", "Sam Curran", "England", PlayerRole.ALL_ROUNDER, 78, 83, BattingHand.LEFT, BowlingStyle.MEDIUM_PACE),
            makePlayer("csk_8", "Ravichandran Ashwin", "India", PlayerRole.ALL_ROUNDER, 64, 89, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("csk_9", "Noor Ahmad", "Afghanistan", PlayerRole.BOWLER, 28, 88, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("csk_10", "Khaleel Ahmed", "India", PlayerRole.BOWLER, 24, 85, bowlStyle = BowlingStyle.FAST),
            makePlayer("csk_11", "Matheesha Pathirana", "Sri Lanka", PlayerRole.BOWLER, 22, 90, bowlStyle = BowlingStyle.FAST),
        )),
        Team("ipl_rcb", "Royal Challengers Bengaluru", "RCB", "India", "league_ipl", 0xFFDC2626, 0xFFF59E0B, "chinnaswamy", listOf(
            makePlayer("rcb_1", "Virat Kohli", "India", PlayerRole.BATTER, 95, 25, strikeRate = 148.0),
            makePlayer("rcb_2", "Phil Salt", "England", PlayerRole.WICKET_KEEPER, 88, 10, strikeRate = 164.0),
            makePlayer("rcb_3", "Rajat Patidar", "India", PlayerRole.BATTER, 87, 15, strikeRate = 156.0),
            makePlayer("rcb_4", "Liam Livingstone", "England", PlayerRole.ALL_ROUNDER, 85, 75, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("rcb_5", "Jitesh Sharma", "India", PlayerRole.BATTER, 82, 10),
            makePlayer("rcb_6", "Tim David", "Australia", PlayerRole.BATTER, 84, 25, strikeRate = 166.0),
            makePlayer("rcb_7", "Krunal Pandya", "India", PlayerRole.ALL_ROUNDER, 77, 83, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("rcb_8", "Bhuvneshwar Kumar", "India", PlayerRole.BOWLER, 46, 88, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("rcb_9", "Yash Dayal", "India", PlayerRole.BOWLER, 28, 84, bowlStyle = BowlingStyle.FAST),
            makePlayer("rcb_10", "Suyash Sharma", "India", PlayerRole.BOWLER, 24, 83, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("rcb_11", "Josh Hazlewood", "Australia", PlayerRole.BOWLER, 28, 92, bowlStyle = BowlingStyle.FAST),
        )),
        Team("ipl_kkr", "Kolkata Knight Riders", "KKR", "India", "league_ipl", 0xFF5B21B6, 0xFFFACC15, "eden_gardens", listOf(
            makePlayer("kkr_1", "Sunil Narine", "West Indies", PlayerRole.ALL_ROUNDER, 83, 91, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("kkr_2", "Quinton de Kock", "South Africa", PlayerRole.WICKET_KEEPER, 88, 10, BattingHand.LEFT),
            makePlayer("kkr_3", "Ajinkya Rahane", "India", PlayerRole.BATTER, 83, 12),
            makePlayer("kkr_4", "Venkatesh Iyer", "India", PlayerRole.ALL_ROUNDER, 84, 68, BattingHand.LEFT, BowlingStyle.MEDIUM_PACE),
            makePlayer("kkr_5", "Rinku Singh", "India", PlayerRole.BATTER, 88, 15, BattingHand.LEFT, strikeRate = 162.0),
            makePlayer("kkr_6", "Andre Russell", "West Indies", PlayerRole.ALL_ROUNDER, 88, 84, bowlStyle = BowlingStyle.FAST, strikeRate = 172.0),
            makePlayer("kkr_7", "Ramandeep Singh", "India", PlayerRole.ALL_ROUNDER, 80, 72, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("kkr_8", "Harshit Rana", "India", PlayerRole.BOWLER, 44, 86, bowlStyle = BowlingStyle.FAST),
            makePlayer("kkr_9", "Vaibhav Arora", "India", PlayerRole.BOWLER, 28, 84, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("kkr_10", "Varun Chakaravarthy", "India", PlayerRole.BOWLER, 24, 91, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("kkr_11", "Anrich Nortje", "South Africa", PlayerRole.BOWLER, 26, 89, bowlStyle = BowlingStyle.FAST),
        )),
        Team("ipl_srh", "Sunrisers Hyderabad", "SRH", "India", "league_ipl", 0xFFEA580C, 0xFF1E293B, "uppal", buildSquad("srh", listOf(
            makePlayer("srh_1", "Travis Head", "Australia", PlayerRole.BATTER, 92, 50, BattingHand.LEFT, strikeRate = 168.0),
            makePlayer("srh_2", "Abhishek Sharma", "India", PlayerRole.ALL_ROUNDER, 89, 68, BattingHand.LEFT, BowlingStyle.OFF_SPIN, strikeRate = 171.0),
            makePlayer("srh_3", "Ishan Kishan", "India", PlayerRole.WICKET_KEEPER, 86, 10, BattingHand.LEFT),
            makePlayer("srh_4", "Heinrich Klaasen", "South Africa", PlayerRole.BATTER, 93, 10, strikeRate = 170.0),
            makePlayer("srh_5", "Nitish Kumar Reddy", "India", PlayerRole.ALL_ROUNDER, 84, 78, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("srh_6", "Pat Cummins", "Australia", PlayerRole.BOWLER, 60, 93, bowlStyle = BowlingStyle.FAST),
            makePlayer("srh_7", "Mohammed Shami", "India", PlayerRole.BOWLER, 36, 91, bowlStyle = BowlingStyle.FAST),
        ), "India")),
        Team("ipl_rr", "Rajasthan Royals", "RR", "India", "league_ipl", 0xFFDB2777, 0xFF1D4ED8, "nms_ahm", buildSquad("rr", listOf(
            makePlayer("rr_1", "Yashasvi Jaiswal", "India", PlayerRole.BATTER, 90, 20, BattingHand.LEFT),
            makePlayer("rr_2", "Sanju Samson", "India", PlayerRole.WICKET_KEEPER, 89, 10),
            makePlayer("rr_3", "Riyan Parag", "India", PlayerRole.ALL_ROUNDER, 85, 72, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("rr_4", "Dhruv Jurel", "India", PlayerRole.BATTER, 83, 10),
            makePlayer("rr_5", "Shimron Hetmyer", "West Indies", PlayerRole.BATTER, 85, 10, BattingHand.LEFT),
            makePlayer("rr_6", "Wanindu Hasaranga", "Sri Lanka", PlayerRole.ALL_ROUNDER, 75, 89, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("rr_7", "Jofra Archer", "England", PlayerRole.BOWLER, 44, 91, bowlStyle = BowlingStyle.FAST),
        ), "India")),
        Team("ipl_dc", "Delhi Capitals", "DC", "India", "league_ipl", 0xFF2563EB, 0xFFDC2626, "wankhede", buildSquad("dc", listOf(
            makePlayer("dc_1", "KL Rahul", "India", PlayerRole.WICKET_KEEPER, 90, 10),
            makePlayer("dc_2", "Jake Fraser-McGurk", "Australia", PlayerRole.BATTER, 86, 15, strikeRate = 172.0),
            makePlayer("dc_3", "Tristan Stubbs", "South Africa", PlayerRole.BATTER, 86, 40),
            makePlayer("dc_4", "Axar Patel", "India", PlayerRole.ALL_ROUNDER, 83, 88, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("dc_5", "Kuldeep Yadav", "India", PlayerRole.BOWLER, 40, 90, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("dc_6", "Mitchell Starc", "Australia", PlayerRole.BOWLER, 50, 93, BattingHand.LEFT, BowlingStyle.FAST),
            makePlayer("dc_7", "T Natarajan", "India", PlayerRole.BOWLER, 22, 86, bowlStyle = BowlingStyle.FAST),
        ), "India")),
        Team("ipl_gt", "Gujarat Titans", "GT", "India", "league_ipl", 0xFF0F172A, 0xFFF59E0B, "nms_ahm", buildSquad("gt", listOf(
            makePlayer("gt_1", "Shubman Gill", "India", PlayerRole.BATTER, 91, 20),
            makePlayer("gt_2", "Jos Buttler", "England", PlayerRole.WICKET_KEEPER, 91, 10),
            makePlayer("gt_3", "Sai Sudharsan", "India", PlayerRole.BATTER, 87, 15, BattingHand.LEFT),
            makePlayer("gt_4", "Rahul Tewatia", "India", PlayerRole.ALL_ROUNDER, 81, 74, BattingHand.LEFT, BowlingStyle.LEG_SPIN),
            makePlayer("gt_5", "Rashid Khan", "Afghanistan", PlayerRole.BOWLER, 68, 95, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("gt_6", "Kagiso Rabada", "South Africa", PlayerRole.BOWLER, 38, 93, bowlStyle = BowlingStyle.FAST),
            makePlayer("gt_7", "Mohammed Siraj", "India", PlayerRole.BOWLER, 30, 89, bowlStyle = BowlingStyle.FAST),
        ), "India")),
        Team("ipl_pbks", "Punjab Kings", "PBKS", "India", "league_ipl", 0xFFB91C1C, 0xFFFDE047, "eden_gardens", buildSquad("pbks", listOf(
            makePlayer("pbks_1", "Shreyas Iyer", "India", PlayerRole.BATTER, 89, 15),
            makePlayer("pbks_2", "Prabhsimran Singh", "India", PlayerRole.WICKET_KEEPER, 83, 10),
            makePlayer("pbks_3", "Glenn Maxwell", "Australia", PlayerRole.ALL_ROUNDER, 87, 76, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("pbks_4", "Marcus Stoinis", "Australia", PlayerRole.ALL_ROUNDER, 84, 78, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("pbks_5", "Shashank Singh", "India", PlayerRole.BATTER, 84, 30),
            makePlayer("pbks_6", "Arshdeep Singh", "India", PlayerRole.BOWLER, 32, 90, BattingHand.LEFT, BowlingStyle.FAST),
            makePlayer("pbks_7", "Yuzvendra Chahal", "India", PlayerRole.BOWLER, 24, 90, bowlStyle = BowlingStyle.LEG_SPIN),
        ), "India")),
        Team("ipl_lsg", "Lucknow Super Giants", "LSG", "India", "league_ipl", 0xFF0284C7, 0xFFF97316, "chinnaswamy", buildSquad("lsg", listOf(
            makePlayer("lsg_1", "Rishabh Pant", "India", PlayerRole.WICKET_KEEPER, 90, 10, BattingHand.LEFT),
            makePlayer("lsg_2", "Mitchell Marsh", "Australia", PlayerRole.ALL_ROUNDER, 86, 75, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("lsg_3", "Nicholas Pooran", "West Indies", PlayerRole.BATTER, 91, 10, BattingHand.LEFT, strikeRate = 166.0),
            makePlayer("lsg_4", "David Miller", "South Africa", PlayerRole.BATTER, 87, 10, BattingHand.LEFT),
            makePlayer("lsg_5", "Ayush Badoni", "India", PlayerRole.BATTER, 81, 45),
            makePlayer("lsg_6", "Ravi Bishnoi", "India", PlayerRole.BOWLER, 28, 88, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("lsg_7", "Mayank Yadav", "India", PlayerRole.BOWLER, 26, 87, bowlStyle = BowlingStyle.FAST),
        ), "India")),

        // Saudi Arabia — Saudi Dunes Premier League (SDPL)
        Team("ksa_riyadh", "Riyadh Falcons", "RYF", "Saudi Arabia", "league_sdpl", 0xFF065F46, 0xFFF5B82E, "riyadh_sdpl", buildSquad("ryf", listOf(
            makePlayer("ryf_1", "Faisal Khan", "Saudi Arabia", PlayerRole.BATTER, 85, 25, strikeRate = 158.0),
            makePlayer("ryf_2", "Babar Azam", "Pakistan", PlayerRole.BATTER, 93, 18),
            makePlayer("ryf_3", "Sikandar Raza", "Zimbabwe", PlayerRole.ALL_ROUNDER, 85, 84, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("ryf_4", "Mohammed Hisham Shaikh", "Saudi Arabia", PlayerRole.WICKET_KEEPER, 79, 10),
            makePlayer("ryf_5", "Zain Ul Abidin", "Saudi Arabia", PlayerRole.ALL_ROUNDER, 76, 81, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("ryf_6", "Shaheen Shah Afridi", "Pakistan", PlayerRole.BOWLER, 46, 92, BattingHand.LEFT, BowlingStyle.FAST),
        ), "Saudi Arabia")),
        Team("ksa_jeddah", "Jeddah Warriors", "JDW", "Saudi Arabia", "league_sdpl", 0xFF0E7490, 0xFFFACC15, "jeddah_sdpl", buildSquad("jdw", listOf(
            makePlayer("jdw_1", "Abdul Waheed Ghaffar", "Saudi Arabia", PlayerRole.ALL_ROUNDER, 82, 78, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("jdw_2", "Rahmanullah Gurbaz", "Afghanistan", PlayerRole.WICKET_KEEPER, 87, 10),
            makePlayer("jdw_3", "Jason Roy", "England", PlayerRole.BATTER, 84, 15),
            makePlayer("jdw_4", "Waji Ul Hassan", "Saudi Arabia", PlayerRole.BATTER, 80, 20),
            makePlayer("jdw_5", "Rashid Khan", "Afghanistan", PlayerRole.BOWLER, 68, 95, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("jdw_6", "Ishtiaq Ahmad", "Saudi Arabia", PlayerRole.BOWLER, 38, 82, bowlStyle = BowlingStyle.FAST),
        ), "Saudi Arabia")),
        Team("ksa_dammam", "Dammam Royals", "DMR", "Saudi Arabia", "league_sdpl", 0xFF7C3AED, 0xFFF5B82E, "riyadh_sdpl", buildSquad("dmr", listOf(
            makePlayer("dmr_1", "Manan Ali", "Saudi Arabia", PlayerRole.BATTER, 79, 15, BattingHand.LEFT),
            makePlayer("dmr_2", "Nicholas Pooran", "West Indies", PlayerRole.WICKET_KEEPER, 91, 10, BattingHand.LEFT),
            makePlayer("dmr_3", "David Miller", "South Africa", PlayerRole.BATTER, 87, 10, BattingHand.LEFT),
            makePlayer("dmr_4", "Usman Najeeb", "Saudi Arabia", PlayerRole.ALL_ROUNDER, 77, 80, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("dmr_5", "Trent Boult", "New Zealand", PlayerRole.BOWLER, 36, 92, bowlStyle = BowlingStyle.FAST),
        ), "Saudi Arabia")),
        Team("ksa_diriyah", "Diriyah Chargers", "DRC", "Saudi Arabia", "league_sdpl", 0xFFB45309, 0xFFFEF08A, "riyadh_sdpl", buildSquad("drc", listOf(
            makePlayer("drc_1", "Alex Hales", "England", PlayerRole.BATTER, 85, 10),
            makePlayer("drc_2", "Bilal Wani", "Saudi Arabia", PlayerRole.ALL_ROUNDER, 77, 79, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("drc_3", "Wanindu Hasaranga", "Sri Lanka", PlayerRole.ALL_ROUNDER, 76, 90, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("drc_4", "Atif-Ur-Rehman", "Saudi Arabia", PlayerRole.BOWLER, 34, 80, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("drc_5", "Naseem Shah", "Pakistan", PlayerRole.BOWLER, 38, 89, bowlStyle = BowlingStyle.FAST),
        ), "Saudi Arabia")),
        Team("ksa_khobar", "Al-Khobar Strikers", "AKS", "Saudi Arabia", "league_sdpl", 0xFF15803D, 0xFFE2E8F0, "jeddah_sdpl", buildSquad("aks", listOf(
            makePlayer("aks_1", "Fakhar Zaman", "Pakistan", PlayerRole.BATTER, 86, 15, BattingHand.LEFT),
            makePlayer("aks_2", "Mohammed Saud", "Saudi Arabia", PlayerRole.BOWLER, 40, 82, bowlStyle = BowlingStyle.FAST),
            makePlayer("aks_3", "Andre Russell", "West Indies", PlayerRole.ALL_ROUNDER, 88, 84, bowlStyle = BowlingStyle.FAST),
            makePlayer("aks_4", "Mustafizur Rahman", "Bangladesh", PlayerRole.BOWLER, 26, 88, BattingHand.LEFT, BowlingStyle.MEDIUM_PACE),
        ), "Saudi Arabia")),
        Team("ksa_neom", "Neom Titans", "NMT", "Saudi Arabia", "league_sdpl", 0xFF0284C7, 0xFF38BDF8, "jeddah_sdpl", buildSquad("nmt", listOf(
            makePlayer("nmt_1", "Mohammad Rizwan", "Pakistan", PlayerRole.WICKET_KEEPER, 89, 10),
            makePlayer("nmt_2", "Tim David", "Australia", PlayerRole.BATTER, 85, 22),
            makePlayer("nmt_3", "Sunil Narine", "West Indies", PlayerRole.ALL_ROUNDER, 82, 91, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("nmt_4", "Haris Rauf", "Pakistan", PlayerRole.BOWLER, 26, 88, bowlStyle = BowlingStyle.FAST),
        ), "Saudi Arabia")),

        // Australia Big Bash League (BBL)
        Team("bbl_sixers", "Sydney Sixers", "SIX", "Australia", "league_bbl", 0xFFEC4899, 0xFF1E293B, "scg", buildSquad("six", listOf(
            makePlayer("six_1", "Josh Philippe", "Australia", PlayerRole.WICKET_KEEPER, 83, 10),
            makePlayer("six_2", "Steve Smith", "Australia", PlayerRole.BATTER, 92, 35),
            makePlayer("six_3", "Moises Henriques", "Australia", PlayerRole.ALL_ROUNDER, 82, 75),
            makePlayer("six_4", "Sean Abbott", "Australia", PlayerRole.BOWLER, 58, 86, bowlStyle = BowlingStyle.FAST),
            makePlayer("six_5", "Ben Dwarshuis", "Australia", PlayerRole.BOWLER, 48, 85, BattingHand.LEFT, BowlingStyle.FAST),
        ), "Australia")),
        Team("bbl_scorchers", "Perth Scorchers", "SCO", "Australia", "league_bbl", 0xFFF97316, 0xFF0F172A, "optus", buildSquad("sco", listOf(
            makePlayer("sco_1", "Finn Allen", "New Zealand", PlayerRole.BATTER, 85, 10),
            makePlayer("sco_2", "Mitchell Marsh", "Australia", PlayerRole.ALL_ROUNDER, 87, 76),
            makePlayer("sco_3", "Josh Inglis", "Australia", PlayerRole.WICKET_KEEPER, 85, 10),
            makePlayer("sco_4", "Ashton Agar", "Australia", PlayerRole.ALL_ROUNDER, 72, 84, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("sco_5", "Jhye Richardson", "Australia", PlayerRole.BOWLER, 44, 88, bowlStyle = BowlingStyle.FAST),
        ), "Australia")),
        Team("bbl_heat", "Brisbane Heat", "HEA", "Australia", "league_bbl", 0xFF06B6D4, 0xFF1E293B, "adelaide", buildSquad("hea", listOf(
            makePlayer("hea_1", "Usman Khawaja", "Australia", PlayerRole.BATTER, 87, 10, BattingHand.LEFT),
            makePlayer("hea_2", "Marnus Labuschagne", "Australia", PlayerRole.BATTER, 87, 50),
            makePlayer("hea_3", "Colin Munro", "New Zealand", PlayerRole.BATTER, 84, 20, BattingHand.LEFT),
            makePlayer("hea_4", "Michael Neser", "Australia", PlayerRole.ALL_ROUNDER, 70, 86, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("hea_5", "Spencer Johnson", "Australia", PlayerRole.BOWLER, 26, 87, BattingHand.LEFT, BowlingStyle.FAST),
        ), "Australia")),
        Team("bbl_stars", "Melbourne Stars", "STA", "Australia", "league_bbl", 0xFF16A34A, 0xFF1E293B, "mcg", buildSquad("sta", listOf(
            makePlayer("sta_1", "Glenn Maxwell", "Australia", PlayerRole.ALL_ROUNDER, 89, 76, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("sta_2", "Marcus Stoinis", "Australia", PlayerRole.ALL_ROUNDER, 85, 79, bowlStyle = BowlingStyle.MEDIUM_PACE),
            makePlayer("sta_3", "Ben Duckett", "England", PlayerRole.BATTER, 87, 10, BattingHand.LEFT),
            makePlayer("sta_4", "Mark Steketee", "Australia", PlayerRole.BOWLER, 36, 84, bowlStyle = BowlingStyle.FAST),
        ), "Australia")),
        Team("bbl_strikers", "Adelaide Strikers", "STR", "Australia", "league_bbl", 0xFF0284C7, 0xFFE2E8F0, "adelaide", buildSquad("str", listOf(
            makePlayer("str_1", "Matthew Short", "Australia", PlayerRole.ALL_ROUNDER, 86, 76, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("str_2", "Travis Head", "Australia", PlayerRole.BATTER, 92, 50, BattingHand.LEFT),
            makePlayer("str_3", "Alex Carey", "Australia", PlayerRole.WICKET_KEEPER, 84, 10, BattingHand.LEFT),
            makePlayer("str_4", "Cameron Boyce", "Australia", PlayerRole.BOWLER, 32, 83, bowlStyle = BowlingStyle.LEG_SPIN),
        ), "Australia")),
        Team("bbl_hurricanes", "Hobart Hurricanes", "HUR", "Australia", "league_bbl", 0xFF7C3AED, 0xFFF8FAFC, "mcg", buildSquad("hur", listOf(
            makePlayer("hur_1", "Ben McDermott", "Australia", PlayerRole.WICKET_KEEPER, 83, 10),
            makePlayer("hur_2", "Tim David", "Australia", PlayerRole.BATTER, 86, 20),
            makePlayer("hur_3", "Nathan Ellis", "Australia", PlayerRole.BOWLER, 36, 87, bowlStyle = BowlingStyle.FAST),
            makePlayer("hur_4", "Riley Meredith", "Australia", PlayerRole.BOWLER, 26, 86, bowlStyle = BowlingStyle.FAST),
        ), "Australia")),

        // Pakistan Super League (PSL)
        Team("psl_lahore", "Lahore Qalandars", "LQ", "Pakistan", "league_psl", 0xFF22C55E, 0xFF0F172A, "gaddafi", buildSquad("lq", listOf(
            makePlayer("lq_1", "Fakhar Zaman", "Pakistan", PlayerRole.BATTER, 87, 15, BattingHand.LEFT),
            makePlayer("lq_2", "Daryl Mitchell", "New Zealand", PlayerRole.ALL_ROUNDER, 86, 70),
            makePlayer("lq_3", "Shaheen Shah Afridi", "Pakistan", PlayerRole.BOWLER, 48, 93, BattingHand.LEFT, BowlingStyle.FAST),
            makePlayer("lq_4", "Haris Rauf", "Pakistan", PlayerRole.BOWLER, 26, 89, bowlStyle = BowlingStyle.FAST),
            makePlayer("lq_5", "Sikandar Raza", "Zimbabwe", PlayerRole.ALL_ROUNDER, 84, 83, bowlStyle = BowlingStyle.OFF_SPIN),
        ), "Pakistan")),
        Team("psl_islamabad", "Islamabad United", "IU", "Pakistan", "league_psl", 0xFFEF4444, 0xFFFACC15, "gaddafi", buildSquad("iu", listOf(
            makePlayer("iu_1", "Shadab Khan", "Pakistan", PlayerRole.ALL_ROUNDER, 81, 86, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("iu_2", "Salman Ali Agha", "Pakistan", PlayerRole.ALL_ROUNDER, 83, 74, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("iu_3", "Azam Khan", "Pakistan", PlayerRole.WICKET_KEEPER, 82, 10),
            makePlayer("iu_4", "Naseem Shah", "Pakistan", PlayerRole.BOWLER, 38, 90, bowlStyle = BowlingStyle.FAST),
        ), "Pakistan")),
        Team("psl_multan", "Multan Sultans", "MS", "Pakistan", "league_psl", 0xFF06B6D4, 0xFF15803D, "karachi", buildSquad("ms", listOf(
            makePlayer("ms_1", "Mohammad Rizwan", "Pakistan", PlayerRole.WICKET_KEEPER, 90, 10),
            makePlayer("ms_2", "Iftikhar Ahmed", "Pakistan", PlayerRole.ALL_ROUNDER, 82, 72, bowlStyle = BowlingStyle.OFF_SPIN),
            makePlayer("ms_3", "Usama Mir", "Pakistan", PlayerRole.BOWLER, 42, 85, bowlStyle = BowlingStyle.LEG_SPIN),
        ), "Pakistan")),
        Team("psl_peshawar", "Peshawar Zalmi", "PZ", "Pakistan", "league_psl", 0xFFFACC15, 0xFF0F172A, "gaddafi", buildSquad("pz", listOf(
            makePlayer("pz_1", "Babar Azam", "Pakistan", PlayerRole.BATTER, 94, 15),
            makePlayer("pz_2", "Saim Ayub", "Pakistan", PlayerRole.BATTER, 86, 52, BattingHand.LEFT),
            makePlayer("pz_3", "Mohammad Haris", "Pakistan", PlayerRole.WICKET_KEEPER, 82, 10),
        ), "Pakistan")),
        Team("psl_karachi", "Karachi Kings", "KK", "Pakistan", "league_psl", 0xFF1D4ED8, 0xFFDC2626, "karachi", buildSquad("kk", listOf(
            makePlayer("kk_1", "David Warner", "Australia", PlayerRole.BATTER, 88, 15, BattingHand.LEFT),
            makePlayer("kk_2", "Shan Masood", "Pakistan", PlayerRole.BATTER, 82, 15, BattingHand.LEFT),
            makePlayer("kk_3", "Hasan Ali", "Pakistan", PlayerRole.BOWLER, 46, 85, bowlStyle = BowlingStyle.FAST),
        ), "Pakistan")),
        Team("psl_quetta", "Quetta Gladiators", "QG", "Pakistan", "league_psl", 0xFF7E22CE, 0xFFF5B82E, "karachi", buildSquad("qg", listOf(
            makePlayer("qg_1", "Saud Shakeel", "Pakistan", PlayerRole.BATTER, 85, 22, BattingHand.LEFT),
            makePlayer("qg_2", "Mohammad Amir", "Pakistan", PlayerRole.BOWLER, 38, 88, BattingHand.LEFT, BowlingStyle.FAST),
            makePlayer("qg_3", "Abrar Ahmed", "Pakistan", PlayerRole.BOWLER, 24, 87, bowlStyle = BowlingStyle.LEG_SPIN),
        ), "Pakistan")),

        // South Africa SA20
        Team("sa20_sec", "Sunrisers Eastern Cape", "SEC", "South Africa", "league_sa20", 0xFFF97316, 0xFF1E293B, "newlands", buildSquad("sec", listOf(
            makePlayer("sec_1", "Aiden Markram", "South Africa", PlayerRole.BATTER, 88, 65),
            makePlayer("sec_2", "Tristan Stubbs", "South Africa", PlayerRole.WICKET_KEEPER, 86, 40),
            makePlayer("sec_3", "Marco Jansen", "South Africa", PlayerRole.ALL_ROUNDER, 77, 90, bowlStyle = BowlingStyle.FAST),
        ), "South Africa")),
        Team("sa20_mict", "MI Cape Town", "MICT", "South Africa", "league_sa20", 0xFF1D4ED8, 0xFFFACC15, "newlands", buildSquad("mict", listOf(
            makePlayer("mict_1", "Ryan Rickelton", "South Africa", PlayerRole.WICKET_KEEPER, 86, 10, BattingHand.LEFT),
            makePlayer("mict_2", "Rashid Khan", "Afghanistan", PlayerRole.BOWLER, 68, 95, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("mict_3", "Kagiso Rabada", "South Africa", PlayerRole.BOWLER, 38, 94, bowlStyle = BowlingStyle.FAST),
        ), "South Africa")),
        Team("sa20_paarl", "Paarl Royals", "PR", "South Africa", "league_sa20", 0xFFDB2777, 0xFF1E3A8A, "newlands", buildSquad("pr", listOf(
            makePlayer("pr_1", "David Miller", "South Africa", PlayerRole.BATTER, 88, 10, BattingHand.LEFT),
            makePlayer("pr_2", "Joe Root", "England", PlayerRole.BATTER, 92, 60),
            makePlayer("pr_3", "Lungi Ngidi", "South Africa", PlayerRole.BOWLER, 26, 86, bowlStyle = BowlingStyle.FAST),
        ), "South Africa")),
        Team("sa20_pc", "Pretoria Capitals", "PC", "South Africa", "league_sa20", 0xFF2563EB, 0xFF94A3B8, "wanderers", buildSquad("pc", listOf(
            makePlayer("pc_1", "Will Jacks", "England", PlayerRole.ALL_ROUNDER, 85, 74),
            makePlayer("pc_2", "Anrich Nortje", "South Africa", PlayerRole.BOWLER, 26, 90, bowlStyle = BowlingStyle.FAST),
        ), "South Africa")),
        Team("sa20_jsk", "Joburg Super Kings", "JSK", "South Africa", "league_sa20", 0xFFFACC15, 0xFF1E40AF, "wanderers", buildSquad("jsk", listOf(
            makePlayer("jsk_1", "Faf du Plessis", "South Africa", PlayerRole.BATTER, 87, 15),
            makePlayer("jsk_2", "Devon Conway", "New Zealand", PlayerRole.WICKET_KEEPER, 87, 10, BattingHand.LEFT),
            makePlayer("jsk_3", "Maheesh Theekshana", "Sri Lanka", PlayerRole.BOWLER, 30, 87, bowlStyle = BowlingStyle.OFF_SPIN),
        ), "South Africa")),
        Team("sa20_dsg", "Durban's Super Giants", "DSG", "South Africa", "league_sa20", 0xFF0284C7, 0xFF1E293B, "wanderers", buildSquad("dsg", listOf(
            makePlayer("dsg_1", "Quinton de Kock", "South Africa", PlayerRole.WICKET_KEEPER, 89, 10, BattingHand.LEFT),
            makePlayer("dsg_2", "Heinrich Klaasen", "South Africa", PlayerRole.BATTER, 93, 10),
            makePlayer("dsg_3", "Keshav Maharaj", "South Africa", PlayerRole.BOWLER, 48, 88, bowlStyle = BowlingStyle.OFF_SPIN),
        ), "South Africa")),

        // England — The Hundred
        Team("eng_oval", "Oval Invincibles", "OI", "England", "league_hundred", 0xFF15803D, 0xFFFACC15, "oval_lon", buildSquad("oi", listOf(
            makePlayer("oi_1", "Will Jacks", "England", PlayerRole.BATTER, 86, 72),
            makePlayer("oi_2", "Sam Curran", "England", PlayerRole.ALL_ROUNDER, 80, 84, BattingHand.LEFT, BowlingStyle.MEDIUM_PACE),
            makePlayer("oi_3", "Adam Zampa", "Australia", PlayerRole.BOWLER, 30, 89, bowlStyle = BowlingStyle.LEG_SPIN),
        ), "England")),
        Team("eng_brave", "Southern Brave", "SB", "England", "league_hundred", 0xFF16A34A, 0xFFF8FAFC, "lords", buildSquad("sb", listOf(
            makePlayer("sb_1", "James Vince", "England", PlayerRole.BATTER, 84, 15),
            makePlayer("sb_2", "Jofra Archer", "England", PlayerRole.BOWLER, 44, 91, bowlStyle = BowlingStyle.FAST),
        ), "England")),
        Team("eng_rockets", "Trent Rockets", "TR", "England", "league_hundred", 0xFFFACC15, 0xFF7C3AED, "edgbaston", buildSquad("tr", listOf(
            makePlayer("tr_1", "Joe Root", "England", PlayerRole.BATTER, 93, 58),
            makePlayer("tr_2", "Rashid Khan", "Afghanistan", PlayerRole.BOWLER, 68, 95, bowlStyle = BowlingStyle.LEG_SPIN),
        ), "England")),
        Team("eng_originals", "Manchester Originals", "MO", "England", "league_hundred", 0xFF1E293B, 0xFF94A3B8, "edgbaston", buildSquad("mo", listOf(
            makePlayer("mo_1", "Jos Buttler", "England", PlayerRole.WICKET_KEEPER, 92, 10),
            makePlayer("mo_2", "Phil Salt", "England", PlayerRole.BATTER, 88, 10),
        ), "England")),
        Team("eng_phoenix", "Birmingham Phoenix", "BP", "England", "league_hundred", 0xFFEA580C, 0xFF1E293B, "edgbaston", buildSquad("bp", listOf(
            makePlayer("bp_1", "Liam Livingstone", "England", PlayerRole.ALL_ROUNDER, 86, 76, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("bp_2", "Ben Duckett", "England", PlayerRole.BATTER, 88, 10, BattingHand.LEFT),
        ), "England")),

        // UAE ILT20
        Team("ilt_mie", "MI Emirates", "MIE", "UAE", "league_ilt20", 0xFF1D4ED8, 0xFFFACC15, "dubai_intl", buildSquad("mie", listOf(
            makePlayer("mie_1", "Nicholas Pooran", "West Indies", PlayerRole.WICKET_KEEPER, 91, 10, BattingHand.LEFT),
            makePlayer("mie_2", "Trent Boult", "New Zealand", PlayerRole.BOWLER, 36, 92, bowlStyle = BowlingStyle.FAST),
        ), "UAE")),
        Team("ilt_gulf", "Gulf Giants", "GG", "UAE", "league_ilt20", 0xFFF97316, 0xFF1E293B, "dubai_intl", buildSquad("gg", listOf(
            makePlayer("gg_1", "Shimron Hetmyer", "West Indies", PlayerRole.BATTER, 85, 10, BattingHand.LEFT),
            makePlayer("gg_2", "Chris Jordan", "England", PlayerRole.BOWLER, 48, 84, bowlStyle = BowlingStyle.FAST),
        ), "UAE")),
        Team("ilt_dubai", "Dubai Capitals", "DCUAE", "UAE", "league_ilt20", 0xFFDC2626, 0xFF1E3A8A, "dubai_intl", buildSquad("dcuae", listOf(
            makePlayer("dcuae_1", "David Warner", "Australia", PlayerRole.BATTER, 88, 10, BattingHand.LEFT),
            makePlayer("dcuae_2", "Sikandar Raza", "Zimbabwe", PlayerRole.ALL_ROUNDER, 85, 84, bowlStyle = BowlingStyle.OFF_SPIN),
        ), "UAE")),
        Team("ilt_adkr", "Abu Dhabi Knight Riders", "ADKR", "UAE", "league_ilt20", 0xFF5B21B6, 0xFFFACC15, "dubai_intl", buildSquad("adkr", listOf(
            makePlayer("adkr_1", "Sunil Narine", "West Indies", PlayerRole.ALL_ROUNDER, 83, 91, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("adkr_2", "Andre Russell", "West Indies", PlayerRole.ALL_ROUNDER, 88, 84, bowlStyle = BowlingStyle.FAST),
        ), "UAE")),
        Team("ilt_vipers", "Desert Vipers", "DV", "UAE", "league_ilt20", 0xFF15803D, 0xFF0F172A, "dubai_intl", buildSquad("dv", listOf(
            makePlayer("dv_1", "Alex Hales", "England", PlayerRole.BATTER, 85, 10),
            makePlayer("dv_2", "Wanindu Hasaranga", "Sri Lanka", PlayerRole.ALL_ROUNDER, 76, 90, bowlStyle = BowlingStyle.LEG_SPIN),
        ), "UAE")),
        Team("ilt_sharjah", "Sharjah Warriorz", "SW", "UAE", "league_ilt20", 0xFF0284C7, 0xFFF5B82E, "dubai_intl", buildSquad("sw", listOf(
            makePlayer("sw_1", "Johnson Charles", "West Indies", PlayerRole.WICKET_KEEPER, 82, 10),
            makePlayer("sw_2", "Maheesh Theekshana", "Sri Lanka", PlayerRole.BOWLER, 30, 87, bowlStyle = BowlingStyle.OFF_SPIN),
        ), "UAE")),

        // Caribbean Premier League (CPL)
        Team("cpl_tkr", "Trinbago Knight Riders", "TKR", "West Indies", "league_cpl", 0xFF7C3AED, 0xFFDC2626, "kensington", buildSquad("tkr", listOf(
            makePlayer("tkr_1", "Nicholas Pooran", "West Indies", PlayerRole.WICKET_KEEPER, 91, 10, BattingHand.LEFT),
            makePlayer("tkr_2", "Andre Russell", "West Indies", PlayerRole.ALL_ROUNDER, 88, 84, bowlStyle = BowlingStyle.FAST),
            makePlayer("tkr_3", "Sunil Narine", "West Indies", PlayerRole.ALL_ROUNDER, 82, 91, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
        ), "West Indies")),
        Team("cpl_gaw", "Guyana Amazon Warriors", "GAW", "West Indies", "league_cpl", 0xFF16A34A, 0xFFFACC15, "kensington", buildSquad("gaw", listOf(
            makePlayer("gaw_1", "Shai Hope", "West Indies", PlayerRole.WICKET_KEEPER, 86, 10),
            makePlayer("gaw_2", "Shimron Hetmyer", "West Indies", PlayerRole.BATTER, 85, 10, BattingHand.LEFT),
            makePlayer("gaw_3", "Gudakesh Motie", "West Indies", PlayerRole.BOWLER, 40, 86, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
        ), "West Indies")),
        Team("cpl_br", "Barbados Royals", "BR", "West Indies", "league_cpl", 0xFFDB2777, 0xFF1E3A8A, "kensington", buildSquad("br", listOf(
            makePlayer("br_1", "Quinton de Kock", "South Africa", PlayerRole.WICKET_KEEPER, 89, 10, BattingHand.LEFT),
            makePlayer("br_2", "Jason Holder", "West Indies", PlayerRole.ALL_ROUNDER, 79, 85, bowlStyle = BowlingStyle.MEDIUM_PACE),
        ), "West Indies")),
        Team("cpl_slk", "St Lucia Kings", "SLK", "West Indies", "league_cpl", 0xFF0284C7, 0xFFFACC15, "kensington", buildSquad("slk", listOf(
            makePlayer("slk_1", "Faf du Plessis", "South Africa", PlayerRole.BATTER, 87, 12),
            makePlayer("slk_2", "Noor Ahmad", "Afghanistan", PlayerRole.BOWLER, 28, 88, bowlStyle = BowlingStyle.LEG_SPIN),
        ), "West Indies")),
        Team("cpl_sknp", "St Kitts & Nevis Patriots", "SKNP", "West Indies", "league_cpl", 0xFFB91C1C, 0xFF15803D, "kensington", buildSquad("sknp", listOf(
            makePlayer("sknp_1", "Evin Lewis", "West Indies", PlayerRole.BATTER, 84, 10, BattingHand.LEFT),
            makePlayer("sknp_2", "Anrich Nortje", "South Africa", PlayerRole.BOWLER, 26, 89, bowlStyle = BowlingStyle.FAST),
        ), "West Indies")),

        // Bangladesh Premier League (BPL)
        Team("bpl_comilla", "Comilla Victorians", "CV", "Bangladesh", "league_bpl", 0xFFDC2626, 0xFF15803D, "mirpur", buildSquad("cv", listOf(
            makePlayer("cv_1", "Litton Das", "Bangladesh", PlayerRole.WICKET_KEEPER, 84, 10),
            makePlayer("cv_2", "Towhid Hridoy", "Bangladesh", PlayerRole.BATTER, 83, 10),
            makePlayer("cv_3", "Mustafizur Rahman", "Bangladesh", PlayerRole.BOWLER, 26, 88, BattingHand.LEFT, BowlingStyle.MEDIUM_PACE),
        ), "Bangladesh")),
        Team("bpl_barishal", "Fortune Barishal", "FB", "Bangladesh", "league_bpl", 0xFFB91C1C, 0xFFFACC15, "mirpur", buildSquad("fb", listOf(
            makePlayer("fb_1", "Tamim Iqbal", "Bangladesh", PlayerRole.BATTER, 85, 10, BattingHand.LEFT),
            makePlayer("fb_2", "Mushfiqur Rahim", "Bangladesh", PlayerRole.WICKET_KEEPER, 85, 10),
        ), "Bangladesh")),
        Team("bpl_rangpur", "Rangpur Riders", "RGR", "Bangladesh", "league_bpl", 0xFF0284C7, 0xFFFACC15, "mirpur", buildSquad("rgr", listOf(
            makePlayer("rgr_1", "Shakib Al Hasan", "Bangladesh", PlayerRole.ALL_ROUNDER, 84, 87, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
            makePlayer("rgr_2", "Khushdil Shah", "Pakistan", PlayerRole.ALL_ROUNDER, 79, 72, BattingHand.LEFT, BowlingStyle.OFF_SPIN),
        ), "Bangladesh")),
        Team("bpl_dhaka", "Dhaka Capitals", "DHK", "Bangladesh", "league_bpl", 0xFF1D4ED8, 0xFF94A3B8, "mirpur", buildSquad("dhk", listOf(
            makePlayer("dhk_1", "Tanzid Hasan", "Bangladesh", PlayerRole.BATTER, 81, 10, BattingHand.LEFT),
            makePlayer("dhk_2", "Taskin Ahmed", "Bangladesh", PlayerRole.BOWLER, 30, 87, bowlStyle = BowlingStyle.FAST),
        ), "Bangladesh")),

        // Sri Lanka LPL
        Team("lpl_jaffna", "Jaffna Kings", "JK", "Sri Lanka", "league_lpl", 0xFF0284C7, 0xFFFACC15, "galle", buildSquad("jk", listOf(
            makePlayer("jk_1", "Pathum Nissanka", "Sri Lanka", PlayerRole.BATTER, 87, 10),
            makePlayer("jk_2", "Charith Asalanka", "Sri Lanka", PlayerRole.BATTER, 85, 58, BattingHand.LEFT),
        ), "Sri Lanka")),
        Team("lpl_galle", "Galle Marvels", "GM", "Sri Lanka", "league_lpl", 0xFF15803D, 0xFFF5B82E, "galle", buildSquad("gm", listOf(
            makePlayer("gm_1", "Alex Hales", "England", PlayerRole.BATTER, 84, 10),
            makePlayer("gm_2", "Maheesh Theekshana", "Sri Lanka", PlayerRole.BOWLER, 30, 87, bowlStyle = BowlingStyle.OFF_SPIN),
        ), "Sri Lanka")),
        Team("lpl_colombo", "Colombo Strikers", "CS", "Sri Lanka", "league_lpl", 0xFF7C3AED, 0xFFFACC15, "galle", buildSquad("cs", listOf(
            makePlayer("cs_1", "Rahmanullah Gurbaz", "Afghanistan", PlayerRole.WICKET_KEEPER, 87, 10),
            makePlayer("cs_2", "Matheesha Pathirana", "Sri Lanka", PlayerRole.BOWLER, 22, 89, bowlStyle = BowlingStyle.FAST),
        ), "Sri Lanka")),
        Team("lpl_kandy", "Kandy Falcons", "KF", "Sri Lanka", "league_lpl", 0xFFDC2626, 0xFFF8FAFC, "galle", buildSquad("kf", listOf(
            makePlayer("kf_1", "Wanindu Hasaranga", "Sri Lanka", PlayerRole.ALL_ROUNDER, 77, 90, bowlStyle = BowlingStyle.LEG_SPIN),
            makePlayer("kf_2", "Kamindu Mendis", "Sri Lanka", PlayerRole.ALL_ROUNDER, 86, 70, BattingHand.LEFT),
        ), "Sri Lanka")),

        // USA Major League Cricket (MLC)
        Team("mlc_wash", "Washington Freedom", "WF", "USA", "league_mlc", 0xFFDC2626, 0xFF1E3A8A, "dallas_gp", buildSquad("wf", listOf(
            makePlayer("wf_1", "Steve Smith", "Australia", PlayerRole.BATTER, 92, 35),
            makePlayer("wf_2", "Travis Head", "Australia", PlayerRole.BATTER, 91, 50, BattingHand.LEFT),
            makePlayer("wf_3", "Saurabh Netravalkar", "USA", PlayerRole.BOWLER, 30, 87, bowlStyle = BowlingStyle.FAST),
        ), "USA")),
        Team("mlc_sf", "San Francisco Unicorns", "SFU", "USA", "league_mlc", 0xFFF97316, 0xFF0F172A, "dallas_gp", buildSquad("sfu", listOf(
            makePlayer("sfu_1", "Finn Allen", "New Zealand", PlayerRole.BATTER, 85, 10),
            makePlayer("sfu_2", "Pat Cummins", "Australia", PlayerRole.BOWLER, 60, 93, bowlStyle = BowlingStyle.FAST),
        ), "USA")),
        Team("mlc_tsk", "Texas Super Kings", "TSK", "USA", "league_mlc", 0xFFFACC15, 0xFF1E40AF, "dallas_gp", buildSquad("tsk", listOf(
            makePlayer("tsk_1", "Faf du Plessis", "South Africa", PlayerRole.BATTER, 87, 15),
            makePlayer("tsk_2", "Devon Conway", "New Zealand", PlayerRole.WICKET_KEEPER, 87, 10, BattingHand.LEFT),
        ), "USA")),
        Team("mlc_miny", "MI New York", "MINY", "USA", "league_mlc", 0xFF1D4ED8, 0xFFFACC15, "dallas_gp", buildSquad("miny", listOf(
            makePlayer("miny_1", "Nicholas Pooran", "West Indies", PlayerRole.WICKET_KEEPER, 91, 10, BattingHand.LEFT),
            makePlayer("miny_2", "Kagiso Rabada", "South Africa", PlayerRole.BOWLER, 38, 93, bowlStyle = BowlingStyle.FAST),
        ), "USA")),
    )
}
