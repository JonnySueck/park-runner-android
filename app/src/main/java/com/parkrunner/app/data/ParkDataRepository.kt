package com.parkrunner.app.data

object ParkDataRepository {

    val defaultLatitude = 45.5231
    val defaultLongitude = -122.6765

    val usStates: List<String> = listOf(
        "Alabama", "Alaska", "Arizona", "Arkansas", "California", "Colorado",
        "Connecticut", "Delaware", "Florida", "Georgia", "Hawaii", "Idaho",
        "Illinois", "Indiana", "Iowa", "Kansas", "Kentucky", "Louisiana",
        "Maine", "Maryland", "Massachusetts", "Michigan", "Minnesota",
        "Mississippi", "Missouri", "Montana", "Nebraska", "Nevada",
        "New Hampshire", "New Jersey", "New Mexico", "New York",
        "North Carolina", "North Dakota", "Ohio", "Oklahoma", "Oregon",
        "Pennsylvania", "Rhode Island", "South Carolina", "South Dakota",
        "Tennessee", "Texas", "Utah", "Vermont", "Virginia", "Washington",
        "West Virginia", "Wisconsin", "Wyoming"
    )

    fun stateParkCount(state: String): Int = when (state) {
        "Oregon" -> 120
        "California" -> 280
        "Washington" -> 140
        "Colorado" -> 96
        "Texas" -> 195
        "New York" -> 180
        "Florida" -> 175
        else -> 90 + (state.length * 4)
    }

    fun initialParks(): List<Park> = listOf(
        Park(
            id = "cedar_ridge",
            name = "Cedar Ridge Park",
            district = "Cedar District",
            surface = "Pine & crushed gravel",
            loopDistanceKm = 2.4,
            elevationGainM = 42,
            baseDistanceKm = 0.4,
            latitude = 45.5256,
            longitude = -122.6788,
            mapX = 0.30f,
            mapY = 0.42f,
            isDiscovered = true,
            isVisited = true,
            ownerName = "Elena R.",
            medal = MedalType.BRONZE,
            statusSummary = "Bronze #3 in 1K Sprint",
            trials = listOf(
                TimedTrial(
                    id = "cedar_1k",
                    name = "1K Ridge Sprint",
                    distanceKm = 1.0,
                    elevationGainM = 14,
                    courseRecordSeconds = 209.4,
                    courseRecordHolder = "Elena R.",
                    userBestSeconds = 228.2,
                    userRank = 4,
                    totalRunners = 48,
                    leaderboard = listOf(
                        TrialLeaderEntry(1, "Elena Rostova", "3:29 /km", "Dec 8", 209.4),
                        TrialLeaderEntry(2, "Marcus Thorne", "3:36 /km", "Dec 11", 216.1),
                        TrialLeaderEntry(3, "Devon Park", "3:42 /km", "Dec 5", 221.8),
                        TrialLeaderEntry(4, "Maya Chen (You)", "3:48 /km", "Today", 228.2, isCurrentUser = true),
                        TrialLeaderEntry(5, "Samira Patel", "3:54 /km", "Dec 2", 234.0)
                    )
                ),
                TimedTrial(
                    id = "cedar_24k",
                    name = "2.4K Full Loop",
                    distanceKm = 2.4,
                    elevationGainM = 42,
                    courseRecordSeconds = 534.0,
                    courseRecordHolder = "Marcus T.",
                    userBestSeconds = null,
                    userRank = null,
                    totalRunners = 32,
                    leaderboard = listOf(
                        TrialLeaderEntry(1, "Marcus Thorne", "3:42 /km", "Dec 10", 534.0),
                        TrialLeaderEntry(2, "Elena Rostova", "3:46 /km", "Dec 4", 542.4),
                        TrialLeaderEntry(3, "ItsSara", "3:55 /km", "Nov 29", 564.1)
                    )
                )
            )
        ),
        Park(
            id = "meadow_park",
            name = "Meadow Park",
            district = "Cedar District",
            surface = "Paved greenway loop",
            loopDistanceKm = 1.6,
            elevationGainM = 18,
            baseDistanceKm = 0.9,
            latitude = 45.5292,
            longitude = -122.6712,
            mapX = 0.68f,
            mapY = 0.28f,
            isDiscovered = true,
            isVisited = true,
            ownerName = "Maya Chen",
            medal = MedalType.GOLD,
            statusSummary = "Gold #1 Course Record",
            trials = listOf(
                TimedTrial(
                    id = "meadow_1k",
                    name = "1K Meadow Sprint",
                    distanceKm = 1.0,
                    elevationGainM = 8,
                    courseRecordSeconds = 214.2,
                    courseRecordHolder = "Maya Chen",
                    userBestSeconds = 214.2,
                    userRank = 1,
                    totalRunners = 64,
                    leaderboard = listOf(
                        TrialLeaderEntry(1, "Maya Chen (You)", "3:34 /km", "Dec 14", 214.2, isCurrentUser = true),
                        TrialLeaderEntry(2, "Devon Park", "3:39 /km", "Dec 10", 219.5),
                        TrialLeaderEntry(3, "Jordan Lee", "3:47 /km", "Dec 3", 227.3)
                    )
                ),
                TimedTrial(
                    id = "meadow_16k",
                    name = "1.6K Loop",
                    distanceKm = 1.6,
                    elevationGainM = 18,
                    courseRecordSeconds = 362.0,
                    courseRecordHolder = "ItsSara",
                    userBestSeconds = 378.4,
                    userRank = 3,
                    totalRunners = 41,
                    leaderboard = listOf(
                        TrialLeaderEntry(1, "ItsSara", "3:46 /km", "Dec 12", 362.0),
                        TrialLeaderEntry(2, "Marcus Thorne", "3:51 /km", "Dec 7", 369.6),
                        TrialLeaderEntry(3, "Maya Chen (You)", "3:56 /km", "Dec 1", 378.4, isCurrentUser = true)
                    )
                )
            )
        ),
        Park(
            id = "elmwood_green",
            name = "Elmwood Green",
            district = "Cedar District",
            surface = "Woodchip & lawn",
            loopDistanceKm = 1.9,
            elevationGainM = 24,
            baseDistanceKm = 1.3,
            latitude = 45.5180,
            longitude = -122.6854,
            mapX = 0.22f,
            mapY = 0.72f,
            isDiscovered = true,
            isVisited = true,
            ownerName = "DevonP",
            medal = MedalType.NONE,
            statusSummary = "Owned by DevonP",
            trials = listOf(
                TimedTrial(
                    id = "elmwood_1k",
                    name = "1K Elm Dash",
                    distanceKm = 1.0,
                    elevationGainM = 12,
                    courseRecordSeconds = 218.5,
                    courseRecordHolder = "DevonP",
                    userBestSeconds = 232.1,
                    userRank = 5,
                    totalRunners = 29,
                    leaderboard = listOf(
                        TrialLeaderEntry(1, "Devon Park", "3:38 /km", "Dec 9", 218.5),
                        TrialLeaderEntry(2, "Samira Patel", "3:43 /km", "Dec 6", 223.0),
                        TrialLeaderEntry(3, "Jordan Lee", "3:50 /km", "Dec 2", 230.2)
                    )
                )
            )
        ),
        Park(
            id = "quarry_crest",
            name = "Quarry Crest Trail",
            district = "Cedar District",
            surface = "Singletrack & limestone",
            loopDistanceKm = 3.1,
            elevationGainM = 84,
            baseDistanceKm = 1.8,
            latitude = 45.5318,
            longitude = -122.6602,
            mapX = 0.76f,
            mapY = 0.62f,
            isDiscovered = false,
            isVisited = false,
            ownerName = "SamiraP",
            medal = MedalType.NONE,
            statusSummary = "Visit to reveal",
            trials = listOf(
                TimedTrial(
                    id = "quarry_1k",
                    name = "Quarry Crest 1K Climb",
                    distanceKm = 1.0,
                    elevationGainM = 48,
                    courseRecordSeconds = 221.0,
                    courseRecordHolder = "SamiraP",
                    userBestSeconds = null,
                    userRank = null,
                    totalRunners = 48,
                    leaderboard = listOf(
                        TrialLeaderEntry(1, "SamiraP", "3:41 /km", "Dec 13", 221.0),
                        TrialLeaderEntry(2, "Marcus Thorne", "3:45 /km", "Dec 10", 225.4),
                        TrialLeaderEntry(3, "Devon Park", "3:49 /km", "Dec 4", 229.1)
                    )
                )
            )
        ),
        Park(
            id = "pinehollow_reserve",
            name = "Pinehollow Reserve",
            district = "Cedar District",
            surface = "Dirt trail",
            loopDistanceKm = 4.0,
            elevationGainM = 112,
            baseDistanceKm = 2.6,
            latitude = 45.5092,
            longitude = -122.6951,
            mapX = 0.48f,
            mapY = 0.80f,
            isDiscovered = true,
            isVisited = true,
            ownerName = "ItsSara",
            medal = MedalType.SILVER,
            statusSummary = "Silver #2 in 4K Loop",
            trials = listOf(
                TimedTrial(
                    id = "pine_4k",
                    name = "4K Hollow Loop",
                    distanceKm = 4.0,
                    elevationGainM = 112,
                    courseRecordSeconds = 918.0,
                    courseRecordHolder = "ItsSara",
                    userBestSeconds = 942.5,
                    userRank = 2,
                    totalRunners = 37,
                    leaderboard = listOf(
                        TrialLeaderEntry(1, "ItsSara", "3:49 /km", "Dec 11", 918.0),
                        TrialLeaderEntry(2, "Maya Chen (You)", "3:55 /km", "Dec 6", 942.5, isCurrentUser = true),
                        TrialLeaderEntry(3, "Jordan Lee", "4:04 /km", "Nov 30", 976.0)
                    )
                )
            )
        )
    )

    fun initialBadges(): List<BadgeItem> = listOf(
        BadgeItem(
            id = "badge_cedar",
            parkId = "cedar_ridge",
            title = "Cedar Ridge",
            subtitle = "First visit & 1K trial",
            tag = "Dec 10",
            isEarned = true,
            kind = BadgeKind.DISCOVERY
        ),
        BadgeItem(
            id = "badge_meadow_cr",
            parkId = "meadow_park",
            title = "Meadowbrook",
            subtitle = "Course record holder",
            tag = "#1 CR",
            isEarned = true,
            kind = BadgeKind.CROWN
        ),
        BadgeItem(
            id = "badge_district_5",
            title = "District Five",
            subtitle = "5 unique parks logged",
            tag = "5 parks",
            isEarned = true,
            kind = BadgeKind.MILESTONE
        ),
        BadgeItem(
            id = "badge_quarry",
            parkId = "quarry_crest",
            title = "???",
            subtitle = "Visit to reveal",
            tag = "1.8 km",
            isEarned = false,
            isLocked = true,
            kind = BadgeKind.LOCKED
        )
    )

    val stateLeaderboard: List<StateLeaderboardEntry> = listOf(
        StateLeaderboardEntry(1, "Elena Rostova", "Max Lvl", 120, 120, 18, 14200, isMaxLevel = true),
        StateLeaderboardEntry(2, "Marcus Thorne", "Lvl 19", 94, 120, 11, 9840),
        StateLeaderboardEntry(3, "ItsSara", "Lvl 15", 78, 120, 7, 7620, isFriend = true),
        StateLeaderboardEntry(42, "Maya Chen (You)", "Lvl 8", 44, 120, 3, 2450, isFriend = true, isCurrentUser = true),
        StateLeaderboardEntry(43, "Devon Park", "Lvl 8", 43, 120, 2, 2390, isFriend = true),
        StateLeaderboardEntry(44, "Samira Patel", "Lvl 7", 39, 120, 4, 2120, isFriend = true)
    )

    val friendsLeaderboard: List<StateLeaderboardEntry> = listOf(
        StateLeaderboardEntry(1, "ItsSara", "Lvl 15", 78, 120, 7, 7620, isFriend = true),
        StateLeaderboardEntry(2, "Maya Chen (You)", "Lvl 8", 44, 120, 3, 2450, isFriend = true, isCurrentUser = true),
        StateLeaderboardEntry(3, "Devon Park", "Lvl 8", 43, 120, 2, 2390, isFriend = true),
        StateLeaderboardEntry(4, "Samira Patel", "Lvl 7", 39, 120, 4, 2120, isFriend = true),
        StateLeaderboardEntry(5, "Jordan Lee", "Lvl 5", 26, 120, 1, 1410, isFriend = true)
    )

    fun levelTiers(stateName: String, totalParks: Int): List<LevelTier> = listOf(
        LevelTier("L1", "Trailhead", 0, 1, "0 XP · 1st park visit"),
        LevelTier("L5", "Pathseeker", 1200, 15, "1,200 XP · 15 parks"),
        LevelTier("L8", "Trailblazer", 2400, 40, "2,400 XP · 40 parks"),
        LevelTier("L12", "Ridge Runner", 4500, 65, "4,500 XP · 65 parks"),
        LevelTier("L20", "Summit Guide", 8500, 95, "8,500 XP · 95 parks"),
        LevelTier("MAX", "State Legend · Lvl 50", 14000, totalParks, "All $totalParks $stateName parks visited", isMax = true)
    )

    fun initialSocialConnections(): List<SocialConnection> = listOf(
        SocialConnection(SocialPlatform.FACEBOOK, isConnected = false, friendsCount = 0),
        SocialConnection(SocialPlatform.TWITTER, isConnected = false, friendsCount = 0),
        SocialConnection(SocialPlatform.INSTAGRAM, isConnected = true, friendsCount = 14)
    )
}
