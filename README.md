# 🔔 알려주숑

> 공지·메시지·사진·PDF를 넣으면 **AI가 마감일을 찾아 일정으로 등록**하고, 마감 전에 **알람처럼 화면 가득** 알려 주는 안드로이드 앱

과제·제출 공지는 카톡, 이메일, 사진, PDF로 흩어져 와서 마감을 놓치기 쉽습니다.
알려주숑은 공지를 그대로 넘기기만 하면 제목·마감 날짜·시간·요약을 정리해 주고, 정해 둔 시간에 알람을 울립니다.

체험 vercel 주소
https://2026-2project.vercel.app/

## 주요 기능

| 기능 | 설명 |
|---|---|
| **AI 마감 추출** | 글을 붙여넣거나 사진·PDF를 올리면 AI가 제목·마감일·시간·요약을 뽑아 줌 |
| **첨부 + 코멘트** | 사진 보관함 / 사진 찍기 / PDF 선택으로 최대 5개 첨부, 아래에 코멘트 추가 (예: "2번 과제만 등록해 줘") |
| **공유하기** | 다른 앱에서 글·사진·PDF를 `공유 → 알려주숑`으로 바로 보내기 |
| **마감 여러 개** | 공지에 마감이 여러 개면 체크 목록으로 보여 주고, 고른 것만 각각 일정으로 등록 (제목·날짜·시간은 눌러서 바로 수정) |
| **직접 입력** | AI 없이 직접 마감을 입력할 수도 있음 |
| **홈 / 캘린더** | 주간 달력과 진행 링으로 그날의 마감 확인, 월간 캘린더로 전체 일정 확인 |
| **전체 화면 알람** | 잠금 화면 위로 꽉 차게 울리는 알람, `중단` / `N분 뒤 다시 알림` 버튼 |
| **알람 설정** | 알람 시점(3일 전 ~ 1분 전) 여러 개 선택, 다시 알림 간격(3/5/7/10분) 선택, 테스트 알람 |
| **재부팅 후 유지** | 휴대폰을 껐다 켜도 알람이 다시 예약됨 |

## 구조

```
[안드로이드 앱]  ──(글 + 첨부 Base64)──▶  [중계 서버 (Vercel)]  ──▶  [학교 AI API]
  Room DB 저장                              API 키는 여기에만 보관        마감일 JSON 응답
  AlarmManager 알람  ◀──────── 마감 목록 JSON ────────┘
```

- **앱에는 AI API 키를 넣지 않습니다.** 앱은 중계 서버만 부르고, 키는 서버 환경 변수에만 있습니다.
- 첨부 파일은 AI 분석에만 쓰고 기기 DB에는 저장하지 않습니다. 서버 로그에도 공지 원문을 남기지 않습니다.

## 기술 스택

- **앱**: Kotlin, Jetpack Compose (Material 3), Navigation Compose
- **저장**: Room (마감 목록), DataStore (알람 설정)
- **알람**: AlarmManager `setAlarmClock`, 전체 화면 알림(Full-screen intent), BootReceiver
- **네트워크**: Retrofit + Gson + OkHttp
- **서버**: Node.js 서버리스 함수 (Vercel), 학교 AI API Gateway (Claude Messages 형식)
- **최소 버전**: Android 8.0 (API 26) 이상

## 폴더 구성

```
app/src/main/java/com/example/allyeojusyong/
├── MainActivity.kt          # 시작 화면, 공유하기로 받은 글·사진·PDF 처리
├── alarm/                   # 알람 예약·울림·전체 화면 알람·재부팅 처리
├── data/                    # Room DB, 마감 데이터, 알람 설정(DataStore)
├── network/                 # 서버 API, 사진 압축·PDF 읽기
└── ui/
    ├── home/                # 홈 화면
    ├── screens/             # 입력, 로딩, 결과, 여러 마감 선택, 상세, 캘린더, 설정
    ├── navigation/          # 화면 이동
    └── theme/               # 앱 색상
server/
├── api/extract.js           # 마감 추출 API (Vercel 함수)
└── dev.js                   # 로컬 개발용 서버
```

## 실행 방법

### 1. 서버

**로컬에서 실행**

```bash
cd server
# server/.env 파일을 만들고 키를 적는다 (git에 올라가지 않음)
# AI_API_KEY=학교에서_받은_키
node --env-file=.env dev.js      # http://localhost:3000
```

**Vercel 배포**: 프로젝트의 Root Directory를 `server`로 지정하고 환경 변수를 넣습니다.

| 환경 변수 | 필수 | 설명 |
|---|---|---|
| `AI_API_KEY` | ✅ | 학교 AI API 키 |
| `APP_KEY` | | 넣으면 같은 값을 가진 앱만 서버를 쓸 수 있음 |
| `AI_MODEL` | | 사용할 모델 (기본값 있음) |
| `AI_BASE_URL` | | AI API 주소 (기본값 있음) |

### 2. 앱

프로젝트 루트의 `local.properties`에 서버 주소를 적고 Android Studio에서 실행합니다.

```properties
# 에뮬레이터에서 내 컴퓨터의 로컬 서버를 쓸 때
SERVER_URL=http://10.0.2.2:3000/
# Vercel에 배포한 서버를 쓸 때
# SERVER_URL=https://<배포 주소>.vercel.app/
APP_KEY=
```
