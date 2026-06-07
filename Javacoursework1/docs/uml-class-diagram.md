# UML Class Diagram - Honor of Kings IMS

This diagram describes the main class structure of the Honor of Kings Information Management System. It focuses on inheritance, interface implementation, aggregation, association, enum usage, and service-layer dependencies.

```mermaid
classDiagram
direction LR

class Main {
  - GameDataManager dataManager
  - AuthenticationService authenticationService
  - RankingService rankingService
  - CombatSimulator combatSimulator
  - RecommendationEngine recommendationEngine
  - InputHelper input
  + main(args: String[]): void
  - run(): void
  - login(): Person
}

class Searchable {
  <<interface>>
  + matches(keyword: String): boolean
}

class Reportable {
  <<interface>>
  + generateReport(): String
}

class Person {
  <<abstract>>
  - id: String
  - name: String
  - password: String
  - role: Role
  + authenticate(inputPassword: String): boolean
  + getBasicInfo(): String
  + isAdmin(): boolean
  + isPlayer(): boolean
}

class Admin {
  - permissions: Set~String~
  + hasPermission(permission: String): boolean
  + grantPermission(permission: String): void
  + revokePermission(permission: String): boolean
  + canManageData(): boolean
}

class Player {
  - level: int
  - wins: int
  - losses: int
  - team: Team
  - ownedHeroes: List~Hero~
  + addHero(hero: Hero): void
  + ownsHero(heroName: String): boolean
  + getWinRate(): double
  + getProfileSummary(): String
}

class Team {
  - id: String
  - name: String
  - members: List~Player~
  - wins: int
  - losses: int
  + addMember(player: Player): void
  + removeMemberById(playerId: String): boolean
  + getAverageLevel(): double
  + getOverview(): String
}

class Hero {
  - id: String
  - name: String
  - type: HeroType
  - attack: int
  - defense: int
  - health: int
  - magicPower: int
  - speed: int
  - compatibleEquipment: List~Equipment~
  - equippedItems: List~Equipment~
  + addCompatibleEquipment(equipment: Equipment): void
  + canEquip(equipment: Equipment): boolean
  + equipItem(equipment: Equipment): void
  + getCombatPower(): int
}

class Equipment {
  - id: String
  - name: String
  - type: EquipmentType
  - attackBonus: int
  - magicBonus: int
  - defenseBonus: int
  - healthBonus: int
  - speedBonus: int
  - critRate: double
  - dodgeRate: double
  - price: int
  - usageCount: int
  - rating: double
  + getPowerScore(): int
  + getRankingScore(): double
  + increaseUsageCount(): void
  + getStatisticsSummary(): String
}

class MatchRecord {
  - id: String
  - date: LocalDate
  - teamA: Team
  - teamB: Team
  - result: MatchResult
  - heroPicks: Map~Player, Hero~
  + addHeroPick(player: Player, hero: Hero): void
  + involvesPlayer(player: Player): boolean
  + involvesTeam(team: Team): boolean
  + getResultForTeam(team: Team): String
  + getSummary(): String
}

class BattleReport {
  - matchId: String
  - heroAName: String
  - heroBName: String
  - winnerName: String
  - combatLogs: List~String~
  - totalRounds: int
  + addLog(log: String): void
  + setWinnerName(winnerName: String): void
  + setTotalRounds(totalRounds: int): void
  + generateReport(): String
}

class Role {
  <<enumeration>>
  ADMIN
  PLAYER
}

class HeroType {
  <<enumeration>>
  MAGE
  TANK
  ASSASSIN
  WARRIOR
  ARCHER
  SUPPORT
}

class EquipmentType {
  <<enumeration>>
  ATTACK
  DEFENSE
  MAGIC
  MOVEMENT
  JUNGLE
}

class MatchResult {
  <<enumeration>>
  WIN
  LOSS
}

class GameDataManager {
  - fileStorageService: FileStorageService
  - admins: List~Admin~
  - players: List~Player~
  - teams: List~Team~
  - heroes: List~Hero~
  - equipment: List~Equipment~
  - matches: List~MatchRecord~
  + saveAllData(): void
  + findUserById(id: String): Person
  + findPlayerByIdOrName(keyword: String): Player
  + addPlayer(player: Player, teamId: String): void
  + deletePlayer(id: String): boolean
}

class AuthenticationService {
  - dataManager: GameDataManager
  + login(userId: String, password: String): Person
}

class FileStorageService {
  - dataDirectory: Path
  - adminsFile: Path
  - playersFile: Path
  - heroesFile: Path
  - equipmentFile: Path
  - teamsFile: Path
  - matchesFile: Path
  + loadAllData(): InitialData
  + saveAllData(admins, players, teams, heroes, equipment, matches): void
}

class RankingService {
  - dataManager: GameDataManager
  + topPlayersByWinRate(limit: int): List~Player~
  + topPlayersByLevel(limit: int): List~Player~
  + topPlayersByMatches(limit: int): List~Player~
  + topEquipmentByScore(limit: int): List~Equipment~
}

class CombatSimulator {
  - random: Random
  + simulate(firstHero: Hero, firstItems: List~Equipment~, secondHero: Hero, secondItems: List~Equipment~): BattleReport
}

class RecommendationEngine {
  + recommendEquipment(hero: Hero, allAvailableEquipment: List~Equipment~): List~Equipment~
}

class DataInitializer {
  + createInitialData(): InitialData
}

class InitialData {
  - admins: List~Admin~
  - players: List~Player~
  - teams: List~Team~
  - heroes: List~Hero~
  - equipment: List~Equipment~
  - matches: List~MatchRecord~
}

class InputHelper {
  - scanner: Scanner
  + readText(prompt: String): String
  + readInt(prompt: String): int
  + readDouble(prompt: String): double
  + confirm(prompt: String): boolean
}

Person <|-- Admin
Person <|-- Player

Searchable <|.. Person
Reportable <|.. Person
Searchable <|.. Hero
Reportable <|.. Hero
Searchable <|.. Equipment
Reportable <|.. Equipment
Searchable <|.. Team
Reportable <|.. Team
Searchable <|.. MatchRecord
Reportable <|.. MatchRecord
Reportable <|.. BattleReport

Person --> Role : uses
Hero --> HeroType : uses
Equipment --> EquipmentType : uses
MatchRecord --> MatchResult : uses

Team "1" o-- "0..*" Player : members
Player "1" --> "0..*" Hero : owns
Hero "1" --> "0..*" Equipment : compatible/equipped
MatchRecord "1" --> "1" Team : teamA
MatchRecord "1" --> "1" Team : teamB
MatchRecord "1" --> "0..*" Player : heroPicks key
MatchRecord "1" --> "0..*" Hero : heroPicks value

Main --> GameDataManager : uses
Main --> AuthenticationService : uses
Main --> RankingService : uses
Main --> CombatSimulator : uses
Main --> RecommendationEngine : uses
Main --> InputHelper : uses

GameDataManager --> FileStorageService : persists data
GameDataManager --> Admin : manages
GameDataManager --> Player : manages
GameDataManager --> Team : manages
GameDataManager --> Hero : manages
GameDataManager --> Equipment : manages
GameDataManager --> MatchRecord : manages

AuthenticationService --> GameDataManager : finds users
RankingService --> GameDataManager : reads ranking data
FileStorageService --> DataInitializer : restores default data
DataInitializer --> InitialData : creates
CombatSimulator --> Hero : reads stats
CombatSimulator --> Equipment : applies bonuses
CombatSimulator --> BattleReport : returns
RecommendationEngine --> Hero : checks type and compatibility
RecommendationEngine --> Equipment : scores
```

