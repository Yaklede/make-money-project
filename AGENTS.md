# 개요

“하루 $1 앱” 300개를 **빠르게·반복가능**하게 런칭하기 위한 **출시 체크리스트**와 **안드로이드 공용 템플릿**입니다. 전제는 Android 우선(인도네시아 현지화), **10MB 이하**, **오프라인 우선**, **민감권한 최소화**, **광고 수익(배너+전면)** 중심입니다.

---

## A. 운영 원칙 (필수)

* **오프라인 퍼스트**: 네트워크 불가 시도 기본 동작 보장 (캐시/로컬 데이터).
* **권한 제로 또는 1개**: 기능형 앱은 STORAGE 접근 없이 SAF(ActivityResult)만, 위치/카메라는 대체 UX 제공.
* **크기 예산**: APK ≤ 10MB, 네이티브 lib 금지, WebP/AVIF, R8 full mode, 리소스 축소.
* **정책 준수**: 광고 노출은 **작업 완료 후 1회 전면**만. 로그인·계정 없음. 민감 데이터 수집 금지.
* **템플릿 재사용**: 4개 아키타입(리스트/계산기/트래커/리마인더)로 전 앱 커버.

---

## B. 모노레포 구조 & 코드 재사용

```
apps/               # 각 앱(패키지명 별) - 최소 커스텀 코드만
  app-xxx/          # ex) id.local.tools.battery
  app-yyy/
common/             # 공용 라이브러리 모듈
  core/             # BaseActivity, DI, theme, utils, review, share
  ui/               # 재사용 UI 컴포넌트(TopBar, Empty, Error, Banner)
  ads/              # AdMob 래퍼 (배너/전면/리워드)
  features/
    listlite/       # 오프라인 리스트 & 검색
    calculator/     # 단위/공식 계산기
    tracker/        # 입력폼 + 로컬 기록(History)
    reminder/       # 알림/WorkManager
scripts/            # 생성/치환 스크립트
fastlane/           # (선택) 배포 자동화
```

---

## C. Android 템플릿 파일 트리(앱 스켈레톤)

```
app-<slug>/
  build.gradle.kts
  src/main/
    AndroidManifest.xml
    java/<pkg>/
      MainActivity.kt
      App.kt
    res/
      values/strings.xml    # 현지화 키
      values-id/strings.xml # Bahasa Indonesia
      mipmap-*/ic_launcher.png
      xml/network_security_config.xml (필요 시)
```

---

## D. Gradle 기본 설정 (프로젝트 root/settings)

```kotlin
// settings.gradle.kts
include(
  ":common:core", ":common:ui", ":common:ads",
  ":common:features:listlite", ":common:features:calculator",
  ":common:features:tracker", ":common:features:reminder",
  ":apps:app-xyz"
)
```

```kotlin
// root build.gradle.kts (요지)
plugins { id("com.android.application") version "8.6.0" apply false
          id("com.android.library") version "8.6.0" apply false
          kotlin("android") version "1.9.24" apply false }
```

---

## E. 공용 라이브러리 의존성 (최소)

* AndroidX: appcompat, activity-ktx, lifecycle-runtime-ktx, constraintlayout
* Material: com.google.android.material
* WorkManager: androidx.work:work-runtime-ktx
* AdMob: com.google.android.gms:play-services-ads
* (선택) Gson/Moshi 한 가지, Room(필요 앱만)

공용 버전은 `common/core/build.gradle.kts` 에 중앙관리.

---

## F. AndroidManifest 최소 예시 (앱)

```xml
<manifest package="id.local.tools.sample" xmlns:android="http://schemas.android.com/apk/res/android">
  <application
      android:name=".App"
      android:allowBackup="false"
      android:usesCleartextTraffic="false"
      android:theme="@style/Theme.App">
    <activity android:name=".MainActivity"
      android:exported="true">
      <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
      </intent-filter>
    </activity>
    <!-- AdMob App ID -->
    <meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" android:value="ca-app-pub-xxxxxxxx~yyyyyyyy"/>
  </application>
</manifest>
```

---

## G. Theme & 리소스(경량)

```xml
<!-- res/values/themes.xml -->
<style name="Theme.App" parent="Theme.Material3.DayNight.NoActionBar" />
```

* 폰트 시스템 폰트 사용(커스텀 폰트 지양), 아이콘은 VectorAsset.

---

## H. 공용 Core (예시 코드)

```kotlin
// common/core/src/main/java/core/BaseActivity.kt
package core
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

abstract class BaseActivity: ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent { AppScaffold { Content() } }
  }
  @Composable abstract fun Content()
}

@Composable fun AppScaffold(content: @Composable ()->Unit){
  MaterialTheme { content() }
}
```

```kotlin
// common/core/src/main/java/core/Utils.kt
package core
import android.content.Intent

fun shareText(activity: android.app.Activity, text: String){
  val i = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
  activity.startActivity(Intent.createChooser(i, null))
}
```

---

## I. 광고 래퍼 (AdMob 최소)

```kotlin
// common/ads/src/main/java/ads/Ads.kt
package ads
import android.app.Activity
import com.google.android.gms.ads.*

object AdsInit {
  fun init(activity: Activity){ MobileAds.initialize(activity) }
}

class Interstitial(private val activity: Activity, private val unitId: String){
  private var ad: com.google.android.gms.ads.interstitial.InterstitialAd? = null
  fun load(){
    com.google.android.gms.ads.interstitial.InterstitialAd.load(
      activity, unitId, AdRequest.Builder().build(),
      object: com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback(){
        override fun onAdLoaded(p0: com.google.android.gms.ads.interstitial.InterstitialAd){ ad = p0 }
      })
  }
  fun show(after: ()->Unit = {}){ ad?.setFullScreenContentCallback(object: FullScreenContentCallback(){
      override fun onAdDismissedFullScreenContent(){ after() }
    }); ad?.show(activity) }
}
```

```kotlin
// 배너 컴포저블 (ComposeView 또는 XML 가능)
// common/ads/src/main/java/ads/Banner.kt
@Composable
fun BannerView(adUnit: String){
  AndroidView(factory = { ctx ->
    AdView(ctx).apply {
      adSize = AdSize.BANNER
      adUnitId = adUnit
      loadAd(AdRequest.Builder().build())
    }
  })
}
```

> 정책: 전면은 **핵심 작업 완료 직후 1회**만 호출. 빈도 제한은 앱별 카운터 SharedPreferences 로 통제.

---

## J. 4대 아키타입 — 공용 피쳐 모듈

### 1) ListLite (오프라인 리스트+검색)

```kotlin
// common/features/listlite/src/main/java/listlite/ListLiteScreen.kt
@Composable
fun ListLiteScreen(title: String, items: List<String>){
  var q by remember { mutableStateOf("") }
  val filtered = remember(q, items){ items.filter{ it.contains(q, true) } }
  Scaffold(topBar={ TopAppBar(title={ Text(title) }) }){ pad ->
    Column(Modifier.padding(pad)){
      OutlinedTextField(q, { q = it }, label={ Text("Cari…") })
      LazyColumn { items(filtered){ Text(it, Modifier.padding(16.dp)) } }
    }
  }
}
```

### 2) Calculator (단위/공식)

```kotlin
// common/features/calculator/Calculator.kt
fun convertKgToLb(kg: Double) = kg * 2.2046226218
```

### 3) Tracker (입력폼 + History)

```kotlin
// common/features/tracker/TrackerRepo.kt
class TrackerRepo(private val ctx: Context){
  private val prefs = ctx.getSharedPreferences("t", Context.MODE_PRIVATE)
  fun add(entry: String){
    val list = getAll().toMutableList(); list.add(0, entry)
    prefs.edit().putString("list", list.joinToString("\n")).apply()
  }
  fun getAll(): List<String> = prefs.getString("list", "")!!.lines().filter{ it.isNotBlank() }
}
```

### 4) Reminder (알림/WorkManager)

```kotlin
// common/features/reminder/Reminder.kt
class RemindWorker(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params){
  override suspend fun doWork(): Result {
    // 알림 띄우기
    return Result.success()
  }
}
```

---

## K. 개별 앱 MainActivity 샘플

```kotlin
// apps/app-xyz/src/main/java/.../MainActivity.kt
class MainActivity: BaseActivity(){
  private lateinit var inter: Interstitial
  @Composable override fun Content(){
    val items = remember { listOf("Telkomsel", "Indosat", "XL", "Tri") }
    Column {
      ListLiteScreen(title = getString(R.string.app_name), items = items)
      BannerView(adUnit = getString(R.string.ad_banner))
    }
  }
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    AdsInit.init(this)
    inter = Interstitial(this, getString(R.string.ad_interstitial)).also { it.load() }
  }
  private fun maybeShowInterstitialAfterTask(){ inter.show() }
}
```

---

## L. 문자열/환경(앱별 치환 포인트)

```xml
<!-- res/values/strings.xml -->
<string name="app_name">Data Saver Lite</string>
<string name="ad_banner">ca-app-pub-xxx/yyy</string>
<string name="ad_interstitial">ca-app-pub-xxx/zzz</string>
<string name="desc_short">Hemat kuota & bersih-bersih cache.</string>
```

* `values-id/strings.xml`에 인도네시아어 번역.

---

## M. 사이즈 예산 & 최적화

* R8 `minifyEnabled true`, `shrinkResources true`, `resConfigs("en","in")`.
* PNG→WebP, vector 우선, raw 사운드는 1~2개로 제한.
* Kotlin stdlib 최소화, reflection 회피, Room은 필요한 앱만.

---

## N. 스토어 정책 & 개인정보

* **데이터 안전(Data Safety)**: “수집하지 않음”, “기기 ID 미수집”, “광고 ID는 Ad SDK 자동 수집” 명시.
* **광고**: 배너 고정 1개, 전면은 1회/행동, 리워드=선택 기능. 아동 타깃 아님.
* **권한**: CAMERA/LOCATION은 필요한 앱만. 백그라운드 위치 금지. 파일 접근은 SAF로 대체.
* **프라이버시 정책**: GitHub Pages 등 정적 페이지에 공용 정책 1개 + 앱명만 치환.

---

## O. QA 체크리스트 (출시 전 공통)

* [ ] 크래시 0 (3대 저가 기기 테스트: 2GB RAM, 안드10/11/12)
* [ ] 오프라인 동작 100% (첫 실행 포함)
* [ ] 권한 요청 없음/필수 최소 1개
* [ ] 전면광고 빈도 제한 확인(동일 세션 1회)
* [ ] 배너 겹침/클릭 오용 없음(정책 준수)
* [ ] 다크모드/RTL 대응(인도네시아는 LTR이지만 안정성)
* [ ] 접근성: 콘텐츠 라벨, 터치 타겟 ≥ 48dp
* [ ] 파일 크기 ≤ 10MB, cold start < 1.5s
* [ ] 문자열 현지화 100%, 인도네시아 달력/형식 확인
* [ ] 앱 아이콘/스크린샷 3장 OK, 단일 핵심 USP 노출

---

## P. Google Play 콘솔 제출 체크리스트

1. **앱 등록**: 패키지명, 인도네시아/인도 현지 타깃 국가 선택
2. **앱 서명**: Play App Signing 사용
3. **광고 선언**: “광고 포함” 체크
4. **콘텐츠 등급**: 설문 완료 (일반)
5. **데이터 안전**: 수집/공유=최소, 광고 ID 자동 수집
6. **타깃 연령**: 13세 이상 일반
7. **출시 채널**: 내부 테스트 → 개방형 테스트(2~7일) → 단계적 롤아웃 10%→30%→100%
8. **스토어 등록정보**: 제목(≤30), 짧은 설명(≤80), 긴 설명(USP 3줄)
9. **그래픽**: 아이콘 512px, 스크린샷 3–6장, Feature Graphic(1024×500)
10. **정책**: 프라이버시 링크, 광고 정책 재확인

---

## Q. ASO 가이드(초간단)

* 키워드: Bahasa 중심(kuota, hemat, offline, ringan, cepat)
* 제목: 핵심 가치 1개+수식어(예: “Data Saver Lite – Hemat Kuota”)
* 첫 스크린샷: 1문장(폰트 크게), 실제 화면 1장
* 리뷰 유도: 3회 사용 시 In-App Review 트리거

---

## R. In-App Review & 평가 유도

```kotlin
// common/core/src/main/java/core/Review.kt
object Review {
  fun maybeAsk(activity: Activity){
    // Play In-App Review 호출 (ReviewManager)
  }
}
```

* 3회 세션·핵심 작업 완료 시 1회만 호출.

---

## S. 릴리즈 파이프라인(선택: GitHub Actions)

```yaml
name: Android CI
on: [push]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: 'temurin', java-version: '21' }
      - name: Gradle Build
        run: ./gradlew clean :apps:app-xyz:bundleRelease
```

---

## T. 신규 앱 생성 스크립트 (치환)

```bash
#!/usr/bin/env bash
# scripts/newapp.sh id.local.tools.datasaver "Data Saver Lite"
PKG=$1; APPNAME=$2; SLUG=${PKG##*.}
cp -r apps/app-skeleton "apps/app-$SLUG"
# 패키지/문자열 치환
fd -t f . "apps/app-$SLUG" | xargs sed -i "s/id.local.tools.skeleton/$PKG/g"
fd -t f strings.xml "apps/app-$SLUG" | xargs sed -i "s/Skeleton/$APPNAME/g"
```

---

## U. 정책 안전 전면광고 패턴

1. 사용자가 **명확한 완료 동작** 수행 → 전면 로드 시도
2. 로드 실패 시 **무시**(대체 없음)
3. 로드 성공 시 **즉시 1회 노출** → 콜백에서 후처리
4. 세션 카운터 저장(하루 1회 제한 가능)

---

## V. 앱별 커스터마이즈 체크리스트 (제작 단계)

* [ ] 패키지명 / 앱명 / 아이콘 치환
* [ ] 기능 타입 선택: List / Calculator / Tracker / Reminder
* [ ] 문자열/데이터 시드 주입(JSON/CSV 10~200행)
* [ ] 배너/전면 광고 단위 ID 교체
* [ ] 현지화(strings-id) 번역 확인
* [ ] 스토어 설명/스크린샷 생성
* [ ] QA 통과 → 내부 테스트 → 개방 테스트

---

## W. 현지화 포맷 예시

```json
// assets/seed_id.json (앱별)
{ "title": "Kode USSD Operator", "items": ["*888# Telkomsel", "*123# Indosat"] }
```

```kotlin
// 앱에서 로드
val seed = assets.open("seed_id.json").reader().readText()
```

---

## X. 개인정보처리방침(요지 템플릿)

* 우리는 계정을 만들지 않으며, 이름/이메일/전화번호 등 **개인정보를 수집하지 않습니다**.
* 광고를 위해 Google AdMob SDK가 **광고 ID**를 사용할 수 있습니다.
* 오프라인 저장 데이터는 기기 내에만 저장되며 서버로 전송되지 않습니다.
* 문의: support@<yourdomain>

---

## Y. 300개 배포 운영 팁

* 카테고리별 **색/아이콘 패턴 재사용**(브랜드 패밀리 인지 강화)
* 주 15개 출고(월 60개) → 5개월 완주
* 성과 상위 20%는 **기능 1개 추가**(리텐션↑), 하위 30%는 **광고 빈도 조정/ASO 수정**

---

## Z. 최종 체크(앱 1개당 3분 루틴)

* [ ] 앱명/아이콘/문자열 치환
* [ ] 배너/전면 ID 입력
* [ ] seed 데이터 주입
* [ ] 빌드 크기 확인
* [ ] QA 5포인트(오프라인/광고/권한/다크/성능)
* [ ] 콘솔 메타/정책/그래픽 업로드
* [ ] 내부→개방→롤아웃

---

# 부록: 초간단 스켈레톤 (Compose 미사용 XML 버전도 가능)

* 필요 시 `common/ui`에 XML-View 버전 컴포넌트 병행.
* 저사양 호환 중요 시 `AppCompat` + RecyclerView 기반으로 교체.

