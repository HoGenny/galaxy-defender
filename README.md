# 🚀 Galaxy Defender: Infinite Stages

**Java Swing 기반의 2D 종스크롤 슈팅 게임**입니다.  
플레이어가 우주선을 조작해 끊임없이 등장하는 적을 격파하고 점수를 올리며, **일정 점수 달성 시 보스전 → 보스 처치 시 스테이지 상승**으로 이어지는 **무한 스테이지(Infinite Stages)** 구조로 설계되었습니다.

---

## ✨ 주요 기능 (Key Features)

- **무한 스테이지 & 난이도 자동 스케일링**
  - 스테이지가 올라갈수록 적 출현 빈도와 전투 난이도가 점진적으로 상승합니다.
- **보스 AI 패턴 시스템**
  - 시간 구간에 따라 **부채꼴 / 조준 / 원형 탄막** 등 단계별 패턴이 전환됩니다.
- **리더보드(Top 5) 영구 저장**
  - `scores.txt`에 **이니셜:점수** 형태로 저장되며, 재실행 후에도 랭킹이 유지됩니다.
  - 동일 이니셜은 최고점만 갱신하고, 상위 5개만 유지합니다.
- **동적 객체 관리**
  - 적/미사일/아이템을 `ArrayList` 기반으로 관리하며, 생성/삭제가 빈번한 상황에 안정적으로 대응합니다.
- **리소스 Safe Mode**
  - 이미지/사운드 리소스가 누락되거나 로드 실패가 발생해도 게임이 중단되지 않도록 예외 처리 및 대체 렌더링을 제공합니다.

---

## 🛠 기술 스택 (Tech Stack)

| Category | Technology |
| :--- | :--- |
| **Language** | Java (**JDK 17 이상 권장**) |
| **GUI** | Java Swing, AWT |
| **File I/O** | `java.io` (BufferedReader / BufferedWriter) |
| **Sound** | `javax.sound.sampled` (AudioSystem, Clip) |
| **IDE** | Eclipse |
| **OS** | Windows / macOS (JVM 기반) |

---

## 🎮 조작 방법 (Controls)

| 입력 | 동작 |
| :--- | :--- |
| 방향키 | 이동 |
| Space | 발사 |
| R | (Game Over 시) 재시작 |

---

## 🚀 실행 방법 (Run Locally)

### 1) Eclipse로 실행
1. Eclipse에서 프로젝트를 Import 합니다.  
2. **메인 클래스 `ShootingGame`** 을 실행합니다.  
   - 패키지명은 `javaFinal` 기준입니다.

### 2) 터미널에서 실행
저장소 루트에서 실행해야 `images/`, `sounds/` 리소스를 찾을 수 있습니다.

```bash
javac -encoding UTF-8 -d bin src/javaFinal/*.java
java -cp bin javaFinal.ShootingGame
```

> `JDK 17` 이상 환경을 권장합니다.

---

## 💾 점수 저장/리더보드 (Leaderboard)

- 게임 오버 시 이니셜을 입력하면 점수가 저장됩니다.
- 점수 파일: `scores.txt`
- 저장 형식: `이니셜: 점수`
- 정렬: 점수 내림차순, **Top 5 유지**
- 동일 이니셜이 이미 존재하면 **더 높은 점수일 때만 갱신**

---

## 🧩 아키텍처 요약 (Game Loop)

게임은 전형적인 **Game Loop (Input → Update → Render)** 구조로 동작합니다.

- **Input**: KeyListener로 이동/발사 입력을 상태 플래그로 관리  
- **Update**: 별도 스레드에서 `Thread.sleep(16)` 기반으로 약 60FPS 갱신  
  - 이동, 스폰, 충돌 판정, 스테이지/보스 전환, 오브젝트 제거 등
- **Render**: `paintComponent(Graphics g)`로 화면 출력  
- **Persistence**: Game Over 시 점수 저장 → 다음 실행에서도 랭킹 유지

---

## 🧱 주요 클래스 구성 (Core Classes)

- **ShootingGame**: 게임 메인 윈도우(JFrame), 진입점(main)
- **GamePanel**: 게임 루프/입력 처리/렌더링 담당
- **GameWorld**: 게임 상태(점수/스테이지/게임오버), 오브젝트 관리, 충돌 처리, 점수 저장/로드
- **Player / Enemy / Boss / Missile / Item**: 게임 엔티티(상태 + update/draw 책임)
- **ScoreEntry**: 점수 데이터 모델(정렬을 위한 Comparable)
- **SoundManager**: 배경음/효과음 재생 및 예외 처리

---

## 🔧 향후 개선 아이디어 (Future Work)

- 스테이지별 적 타입 다양화 및 패턴 확장
- 아이템 종류 확장(방어막, 폭탄 등) 및 밸런스 조정
- 메뉴/난이도 선택/사운드 설정 등 UI 기능 보강
- MVC 분리 수준을 높이는 리팩토링