# Tysiąc – aplikacja webowa z agentem RL

Aplikacja do gry w **dwuosobowego Tysiąca** (człowiek vs agent) – część pracy inżynierskiej
„Projekt i implementacja środowiska webowego oraz agenta uczonego ze wzmocnieniem do dwuosobowej
wersji gry karcianej Tysiąc”. Agent (MaskablePPO) jest trenowany w Pythonie (projekt `ProjektARISzCz`),
eksportowany do ONNX i uruchamiany w Javie przez ONNX Runtime.

## Architektura

```
React + TypeScript (Vite)  ──REST + WebSocket (JSON)──►  Spring Boot 4 · Java 21
                                                          ├─ REST API + WebSocket   (controller)
                                                          ├─ serwis gry · silnik Java (service/match, engine)
                                                          ├─ serwis agenta, ONNX Runtime (agent, service/aimodel)
                                                          └─ konta, historia, statystyki ──► PostgreSQL (Liquibase)
```

| Warstwa  | Technologia                         | Zastosowanie                                      |
|----------|-------------------------------------|---------------------------------------------------|
| Backend  | Spring Boot 4.0, Java 21            | REST, WebSocket, logika gry                       |
| Model    | ONNX + ONNX Runtime (Java)          | inferencja agenta PPO bez Pythona                 |
| Dane     | PostgreSQL + Liquibase, JPA/Hibernate | konta, partie, rozdania, ruchy, statystyki      |
| Frontend | React 19 + TypeScript (Vite)        | interfejs gry w przeglądarce                      |
| Testy    | JUnit 5, Mockito, MockMvc, Vitest, Testing Library, Playwright | jednostkowe, integracyjne, zgodności silników, E2E |
| Narzędzia| Docker, docker compose, Swagger UI  | uruchamianie, dokumentacja API                    |

## Struktura projektu

```
src/main/java/com/tysiac
├── config/          WebConfig (CORS), WebSocketConfig, JpaAuditingConfig, OpenApiConfig, AgentProperties
├── engine/          czysty silnik gry (bez Springa): ThousandRound, ThousandMatch, Card, Rules…
├── agent/           agent: AuctionHeuristic (licytacja), GameAgent, HeuristicCardPlayer (zapas bez modelu)
│   └── onnx/        ObservationEncoder (port rl_env.py), OnnxPolicyModel, OnnxCardPlayer
├── model/           encje JPA + DTO + mappery, po jednym pakiecie na obszar
│   ├── player/  aimodel/  match/  round/  move/
│   ├── game/        stan gry dla frontendu (GameSession, GameStateMapper, dto/)
├── repository/      Spring Data JPA (player, aimodel, match, round, move)
├── service/         player, match (przebieg partii), agent (fabryka przeciwnika),
│                    aimodel (rejestr modeli ONNX)
├── controller/      player, match (+ GameWebSocketHandler)
└── exception/       GlobalExceptionHandler, ApiError, NotFoundException

src/main/resources/db/changelog   migracje Liquibase (001–008)
models/                           modele agenta .onnx (eksport z Pythona)
tysiac-frontend/                  React + TypeScript
```

**Dlaczego osobny pakiet `engine`?** Zasady gry nie zależą od Springa ani bazy – da się je testować
w milisekundach i porównać 1:1 z silnikiem z Pythona. Serwisy tylko orkiestrują: ruch człowieka →
walidacja w silniku → ruchy agenta → zapis rozliczonego rozdania.

## Uruchomienie

### Wszystko w Dockerze
```bash
docker compose up --build
```
Gra: http://localhost:5173 · API/Swagger: http://localhost:8080/swagger-ui.html

### Bez Dockera (baza H2 w pliku, profil `local`)
```powershell
.\mvnw spring-boot:run "-Dspring-boot.run.profiles=local"   # albo w IntelliJ: Active profiles = local
cd tysiac-frontend; npm install --legacy-peer-deps; npm run dev                  # http://localhost:5173
```

### Tryb deweloperski z PostgreSQL
```bash
docker compose up -d db              # PostgreSQL na :5432 (tysiac/tysiac)
./mvnw spring-boot:run               # backend na :8080 (Liquibase sam tworzy schemat)
cd tysiac-frontend
npm install --legacy-peer-deps
npm run dev                          # frontend na :5173 (proxy /api i /ws na :8080)
```

## Testy

```bash
./mvnw test                          # backend
cd tysiac-frontend
npm test                             # Vitest + Testing Library
npm run typecheck && npm run lint
npx playwright install chromium && npm run e2e   # E2E (wymaga działającego backendu)
```

| Test | Co sprawdza |
|------|-------------|
| `CompatibilityTest` | **zgodność silników Python ↔ Java**: 100 rozdań z `main.py`/`rl_env.py` odtworzonych w Javie – licytacja, maski legalnych ruchów, wektory obserwacji v1/v2, ruchy bota, punkty |
| `OnnxPolicyModelTest` | ONNX Runtime w Javie daje te same logity i decyzje co sieć w Pythonie |
| `ThousandRoundTest`, `ThousandMatchTest`, `RulesTest` | zasady: licytacja, musik, obowiązek koloru/atutu, meldunki, beczka, rozliczenie |
| `AuctionHeuristicTest`, `HeuristicCardPlayerTest`, `OnnxCardPlayerTest` | agenci, maskowanie akcji, reguła „zawsze melduj” |
| `*ServiceTest` | logika serwisów (Mockito) |
| `*ControllerTest` | REST: walidacja, kody HTTP, format błędów (`@WebMvcTest`) |
| `GameRepositoriesTest` | zapytania JPQL na schemacie z Liquibase (`@DataJpaTest`) |
| `MatchFlowIntegrationTest` | pełny przepływ: gracz → partia → rozdanie i ruchy w bazie |
| `GameStateMapperTest` | kolejność kart na ręce: ♥ ♣ ♦ ♠, w kolorze od asa do dziewiątki |
| frontend `*.test.ts(x)` | komponenty (karta, ręka, licytacja, panel akcji, tabela wyników, nakładka gry), hook `useMatch`, klient API |
| `e2e/game.spec.ts` | Playwright: gracz rozgrywa całe rozdanie z przeciwnikiem AI, przegląda wyniki i lewy |

## Funkcje

- **konto z hasłem** (rejestracja, logowanie; hasło przechowywane jako skrót PBKDF2) albo **gra jako gość**
- nowa partia z **przeciwnikiem AI** (agent PPO, model ONNX z `tysiac.agent.default-model`)
- pełne zasady: **licytacja, musik wybierany w ciemno** (odkryty tylko wzięty, także przeciwnik AI nie zna drugiego), odkładanie kart, deklaracja, meldunki, atut, beczka, gra do 1000
- zagrane karty obu graczy zostają chwilę na środku stołu, potem lewa schodzi
- podświetlenie legalnych kart, blokada nielegalnych ruchów także po stronie serwera
- stół w centrum: przeciwnik u góry, Twoja ręka na dole (♥ ♣ ♦ ♠, w kolorze od asa), nad stołem rozdanie, kto ile gra, atut i meldunki
- w nakładce (Esc zamyka): **tabela wyników jak na kurniku** – kto grał i za ile, punkty za rozdanie i stan – oraz **wszystkie lewy rozdania** do przejrzenia wstecz
- **statystyki gracza** (wygrane, ugrane kontrakty, ostatnie partie); partie, rozdania i ruchy zapisywane w bazie (Liquibase 001–008)
- REST API + WebSocket (`/ws/matches?matchId=…`)

## Model agenta (ONNX)

Pliki w `models/` to sieci polityki wyeksportowane z checkpointów MaskablePPO
(`tuned_v2_long` – model końcowy z pracy, `bc_ppo_v2_long`, `tuned_v2_mix`). Eksport nowego modelu:

```bash
cd ../ProjektARISzCz
pip install onnx onnxruntime
python export_onnx.py --model models/tuned_v2_long.zip --out ../tysiac-gra-master/models/tuned_v2_long.onnx
python export_compat_fixtures.py --rounds 100 --out ../tysiac-gra-master/src/test/resources/compat/rounds.txt
```

Nowe pliki `.onnx` są rejestrowane w bazie przy starcie serwera; z człowiekiem gra model z konfiguracji
(`tysiac.agent.default-model`), a każda partia zapisuje, którym modelem grał agent (`game_match.ai_model_id`).
Porównanie agenta z innymi strategiami (losową, heurystyczną) jest częścią treningu i ewaluacji w Pythonie. Wersja obserwacji (145 albo 205 cech)
jest rozpoznawana po rozmiarze wejścia sieci.

## Dalsze kroki

- sesja po stronie serwera (Spring Security + JWT) – teraz zalogowany gracz jest zapamiętany w przeglądarce
- licytacja wspierana przez model (w pracy – rozszerzenie), środowisko PettingZoo po stronie treningu
