<picture><source media="(prefers-color-scheme: dark)" srcset="docs/cover-dark.webp" /><img src="docs/cover-light.webp" width="100%" alt="Galaxy Defender: Java Swing으로 만든 무한 스테이지 종스크롤 슈팅 게임. 스테이지 전환, 보스전, Top 5 리더보드 화면" /></picture>

**Java Swing으로 만든 무한 스테이지 종스크롤 슈팅 게임입니다.**

> 2025.12 · 개인 프로젝트 · Java 프로그래밍 기말 프로젝트

우주선을 조작해 끊임없이 나오는 적을 격파하며 점수를 올립니다. 일정 점수를 넘으면 보스가 나오고, 보스를 잡으면 다음 스테이지로 넘어가는 구조가 끝없이 이어집니다. 게임 루프와 엔티티 구조부터 보스 패턴, 점수 저장까지 직접 설계했습니다.

## 주요 기능

- **무한 스테이지:** 스테이지가 오를수록 적이 더 자주 나오고 난이도가 올라갑니다.
- **보스 패턴:** 시간이 지남에 따라 부채꼴, 조준, 원형 탄막으로 패턴이 바뀝니다.
- **Top 5 리더보드:** 점수를 `scores.txt`에 저장해 게임을 다시 켜도 순위가 유지됩니다.
- **동적 객체 관리:** 적, 미사일, 아이템을 `ArrayList`로 관리해 생성과 삭제가 잦아도 안정적으로 동작합니다.
- **리소스 예외 처리:** 이미지나 사운드 파일이 없거나 불러오지 못해도 게임이 멈추지 않고 대체 화면을 그립니다.

## 기술 스택

| 구분 | 사용 기술 |
| :--- | :--- |
| 언어 | Java (JDK 17 이상 권장) |
| GUI | Java Swing, AWT |
| 파일 입출력 | `java.io` (BufferedReader, BufferedWriter) |
| 사운드 | `javax.sound.sampled` (AudioSystem, Clip) |
| 개발 환경 | Eclipse |

## 실행 방법

**터미널**

저장소 루트에서 실행해야 `images/`, `sounds/` 리소스를 찾을 수 있습니다.

```bash
javac -encoding UTF-8 -d bin src/javaFinal/*.java
java -cp bin javaFinal.ShootingGame
```

**Eclipse**

1. 프로젝트를 Import합니다.
2. `javaFinal` 패키지의 `ShootingGame` 클래스를 실행합니다.

**조작**

| 입력 | 동작 |
| :--- | :--- |
| 방향키 | 이동 |
| Space | 발사 |
| R | 게임 오버 후 재시작 |

## 구조

게임은 입력 → 갱신 → 렌더링을 반복하는 게임 루프로 동작합니다.

- **입력:** `KeyListener`로 이동과 발사 입력을 상태 플래그로 관리합니다.
- **갱신:** 별도 스레드에서 `Thread.sleep(16)`으로 약 60FPS마다 이동, 생성, 충돌 판정, 스테이지·보스 전환을 처리합니다.
- **렌더링:** `paintComponent(Graphics g)`로 화면을 그립니다.

| 클래스 | 역할 |
| :--- | :--- |
| `ShootingGame` | 메인 윈도우(JFrame)와 진입점 |
| `GamePanel` | 게임 루프, 입력 처리, 렌더링 |
| `GameWorld` | 점수·스테이지·게임 오버 상태, 객체 관리, 충돌 처리, 점수 저장 |
| `Player`, `Enemy`, `Boss`, `Missile`, `Item` | 게임 엔티티 (상태와 update·draw) |
| `ScoreEntry` | 점수 데이터 모델 (정렬용 Comparable) |
| `SoundManager` | 배경음과 효과음 재생, 예외 처리 |

## 리더보드

- 게임 오버 때 이니셜을 입력하면 `이니셜: 점수` 형식으로 `scores.txt`에 저장됩니다.
- 점수 내림차순으로 상위 5개만 남깁니다.
- 같은 이니셜이 있으면 더 높은 점수일 때만 갱신합니다.

## 앞으로 할 일

- 스테이지별 적 종류와 패턴 늘리기
- 방어막, 폭탄 같은 아이템 추가와 밸런스 조정
- 메뉴, 난이도 선택, 사운드 설정 화면 추가
- MVC 구조로 더 나누는 리팩터링
