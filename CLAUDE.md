# CLAUDE.md

## Git / GitHub authentication (BẮT BUỘC)

- Remote: `https://github.com/KhangTranMinh/pokepoke-android.git` (branch chính: `main`).
- **`main` được bảo vệ (ruleset):** không push thẳng, không force push; chỉ merge qua PR khi CI (`.github/workflows/ci.yml`) xanh; chỉ cho phép **Create a merge commit** (mỗi PR là một "bong bóng" trên cây git: rẽ ra, 1 commit `Txx`, nhập lại bằng commit merge). Ruleset **không** bắt branch phải cập nhật theo `main` (strict tắt), không cần bấm *Update branch*. **Chỉ user merge PR** — agent không bao giờ merge, không bypass rule.
- **Không bao giờ xoá branch `release/*`**, ở local lẫn remote, kể cả khi đã merge, đã phát hành, hoặc khi được nhờ dọn branch cũ / branch đã merge (khi dọn thì bỏ qua các branch này).
- **CD:** workflow *Distribute · QA* (`.github/workflows/distribute-qa.yml`, tự chạy khi merge PR `bump/` chỉ đổi `version.properties` vào `release/**`) , *Distribute · STG* (`distribute-stg.yml`, chỉ chạy tay từ `release/*`) và *Distribute · Prod* (`distribute-prod.yml`, tag `v*`) gọi lane fastlane cùng tên `distribute_qa` / `distribute_stg` / `distribute_prod` (Firebase App Distribution) — xem `docs/design/build.md` §12.2, §12.6. User chạy được cùng lane ở máy. Agent không tạo / xoá branch `release/*`, không push tag, chỉ chạy lane với `dry_run:true`.
- **Chỉ được dùng token trong `configs/credentials/.env` (biến `GITHUB_TOKEN`)** cho mọi thao tác với GitHub của project này. KHÔNG dùng token/credential global (osxkeychain, `gh auth`, `GITHUB_TOKEN`/`GH_TOKEN` có sẵn trong shell, ...).
- `git push/pull/fetch`: repo đã được cấu hình credential helper local (`git config --local credential.helper`) đọc token từ `configs/credentials/.env` và đã tắt helper global. Không sửa / không thêm helper khác; không nhúng token vào remote URL.
- `gh` CLI / GitHub API: luôn truyền token từ file, ví dụ:
  ```sh
  GH_TOKEN=$(grep '^GITHUB_TOKEN=' configs/credentials/.env | cut -d= -f2-) gh pr create ...
  ```
- Không bao giờ in token ra output, commit file `.env`, hay ghi token vào file nào khác. `configs/credentials/` đã nằm trong `.gitignore`.
- Signing: `configs/signing/release.*` (keystore + mật khẩu release) **không bao giờ commit / in ra**; `configs/signing/debug.*` được commit (khóa debug dùng chung).
- Config môi trường (`docs/design/build.md` §4b): `configs/env/secrets.toml` **không bao giờ commit / in ra**; `configs/env/config.toml` và `secrets.example.toml` được commit. Giá trị theo flavor (URL, cờ, secret) đặt ở `configs/env/`, không hardcode trong `build-logic`.
- CD (`docs/design/build.md` §12): JSON key service account Firebase (`configs/credentials/github-cd.json`, `prod-github-cd.json`) chỉ nằm ở máy user (thư mục đã gitignore) và trong GitHub Environment secrets; `RELEASE_KEYSTORE_BASE64`, `RELEASE_PROPERTIES` chỉ trong Environment secrets — **không bao giờ commit / in ra / đọc nội dung** (agent chỉ kiểm tra file tồn tại); workflow ghi các file này từ secret và xoá ở bước cuối.

## Implement project (dành cho agent)

- **Bắt đầu từ [`docs/tasks.md`](docs/tasks.md)**: làm task đầu tiên chưa tick, theo đúng thứ tự, đủ DoD rồi mới sang task sau.
- **Mỗi lần chỉ làm 1 task** (bắt buộc), mỗi task một branch + một PR. Các task làm **liền nhau, không chờ merge**:
  1. Bắt đầu: task trước **chưa merge** → `git switch -c task/Txx-<slug>` từ branch của task trước; đã merge hết → `git switch main && git pull --ff-only` rồi mới tạo branch (vd. `task/T14-app-shell`). Commit docs-only: branch `docs/<slug>`.
  2. Implement → DoD xanh ở local → tick `[x]` trong `docs/tasks.md` → commit (quy tắc bên dưới).
  3. **Opus review** commit ở local trước khi mở PR; sửa theo review (vẫn 1 commit). Sau đó `git push -u origin <branch>` → tạo PR vào `main` bằng `gh pr create` (token theo mục trên). Tiêu đề PR = dòng đầu commit; body: tóm tắt, kết quả DoD, quyết định đã ghi vào `decisions.md`, cuối body có dòng attribution theo quy định của harness.
  4. Chờ CI: `gh pr checks <số PR> --watch`. ⏸ CI đang **tạm tắt** (`CI_SKIP` trong `ci.yml`, build.md §10): check `build` xanh ngay nên **bắt buộc** chạy lệnh "Giống CI" (build.md §9) ở local trước khi push và ghi kết quả vào body PR. CI đỏ → sửa trên branch đó (xem quy tắc fixup bên dưới), push lại, chờ tới khi xanh.
  5. Báo user link PR + tóm tắt + kết quả DoD / CI + quyết định, rồi làm tiếp task sau (bước 1). **Không merge.** User merge các PR **theo đúng thứ tự**; PR xếp chồng còn hiện cả commit của PR trước cho tới khi PR đó được merge.
- **Release** (`docs/design/build.md` §12.5): fix bug cho bản đang release thì làm trên branch `fix/<slug>` tạo từ `release/vX.Y.Z`, PR vào `release/vX.Y.Z` (vẫn 1 commit). Bump version: branch `bump/vX.Y.Z-<versionCode>`, chỉ sửa `version.properties`, PR vào `release/vX.Y.Z`. Mỗi version một branch `release/vX.Y.Z` (= tag `vX.Y.Z` = `version.properties`); PR đầu tiên trên branch release là bump version. Hotfix: user cắt branch `release/vX.Y.(Z+1)` mới từ tag trước. Version **chỉ đổi trên `release/*`**, không đổi trên `main`. Đưa release về `main`: branch `merge/release-vX.Y.Z-<ngày>` tạo từ `release/vX.Y.Z`, `git merge origin/main`, PR vào `main`; đây là PR duy nhất được chứa nhiều commit. Không bao giờ tự tạo / xoá branch `release/*` hay push tag; việc đó do user làm.
- **Mỗi task = đúng 1 commit** (bắt buộc):
  - Chỉ commit khi DoD đã xanh; không commit dở dang giữa chừng, không gộp 2 task vào 1 commit, không tách 1 task thành nhiều commit.
  - Commit chứa trọn task: code, test, ảnh screenshot Roborazzi, dấu `[x]` trong `docs/tasks.md`, dòng mới trong `docs/decisions.md` (nếu có).
  - Message: dòng đầu `Txx: <tóm tắt>` (2 chữ số: `T01`, `T17`); body liệt kê ý chính và các quyết định đã ghi vào `decisions.md`; cuối message có dòng `Co-Authored-By` theo quy định của harness.
  - Phát hiện lỗi của task trước khi đang làm task sau: task đó **chưa merge** thì sửa luôn trong commit của task hiện tại, ghi `Fix Tyy: <mô tả>` trong body; **đã merge** thì sửa bằng một PR riêng.
  - **Không bao giờ** amend / rebase / force push commit đã nằm trên `main`. Riêng branch task **chưa merge**: sửa sau review / CI đỏ bằng `git commit --fixup=<commit task>` → `git rebase -i --autosquash main` (không tương tác: `GIT_SEQUENCE_EDITOR=: git rebase -i --autosquash main`) → `git push --force-with-lease`, để PR vẫn đúng 1 commit (đã có branch xếp chồng phía trên → rebase từ branch trên cùng với `--update-refs`). `main` đổi trong lúc chờ → chỉ cần `git rebase main` rồi `--force-with-lease` khi PR bị conflict.
- Tài liệu (thứ tự ưu tiên khi mâu thuẫn): `docs/design/contracts.md` > `docs/design/layers.md` > `docs/design/screens.md` > `docs/design/designsystem.md`, `docs/design/deeplinks.md`, `docs/design/build.md` > `docs/plan.md` > `docs/requirements.md`.
- **Không dừng lại để hỏi.** Chỗ tài liệu chưa nói rõ: chọn phương án đơn giản nhất, nhất quán với tài liệu, rồi ghi vào `docs/decisions.md`. Lệch khỏi tài liệu (version, API thư viện khác thực tế) cũng phải ghi.
- Version thư viện: chỉ dùng version trong `docs/design/build.md` §1; lỗi tương thích → làm theo build.md §1.3.
- API thư viện mới (Navigation 3, Material3 Adaptive, AGP 9 DSL): khi không chắc, đọc sources jar / KDoc của version đã pin trong Gradle cache, không đoán.

## Quy ước code

- **App đang trong giai đoạn phát triển, chưa có người dùng: không cần quan tâm migration hay tương thích bản cũ (dữ liệu DataStore / Room đã lưu, deeplink, key, tên sự kiện). Đổi thẳng, không giữ tên cũ, không viết code chuyển dữ liệu. Bỏ quy tắc này khi phát hành prod lần đầu.**
- Package = namespace module: `com.khangtm.pokepoke.<core|ui|business|feature>.<name>[.api|.impl]` (vd. `:ui:translation` → `com.khangtm.pokepoke.ui.translation`); `:app` → `com.khangtm.pokepoke`; `:debugtool` → `com.khangtm.pokepoke.debugtool`.
- **Đặt tên:** `Store` chỉ dùng cho khái niệm trong code (nơi giữ trạng thái / lưu trữ, vd. `KeyValueStore`); những gì trả bằng tiền thật là **Payment** (`:feature:payment`, `payment_*`); kho quà đổi bằng credit vẫn là **Rewards**.
- **Nhóm module** (`docs/design/build.md` §11): `:core:*` = hạ tầng **dùng chung, sẽ publish** — chỉ phụ thuộc `:core:*`, thư viện ngoài chỉ lấy từ catalog `pokepoke` / `coreLibs` (không `libs.*`), không string / resource riêng của app; `:ui:*` = UI riêng của app (`designsystem` = mọi thứ vẽ: theme, icon, component; `state` = kiểu ViewModel dùng để nói với màn hình, không phụ thuộc `designsystem`; `translation`); `:business:*`, `:feature:*`, `:app`, `:debugtool`.
- Kotlin source ở `src/main/kotlin`, test ở `src/test/kotlin`.
- Chỉ `:app` được phụ thuộc module `:impl` (feature, business, core) và `:debugtool` (build tự kiểm tra).
- **`:core:*` không biết DI** (layers.md §5 luật 15): không Dagger / Hilt; cài đặt `internal`, mở hàm tạo cùng tên type; `:app` nối trong `di/core/` (một file một module core). `:app` `di/` chia thư mục con (`core/`, `backend/`, `config/`, `push/`, `crash/`, `heartbeat/`), không file nào nằm trực tiếp.
- Đường dẫn module trong `build-logic` (dependency tự thêm, luật kiến trúc, ngưỡng Kover, debugtool) **không hardcode**: khai báo ở `configs/build/structure.toml` (`docs/design/build.md` §3a). Thêm module / luật mới → sửa file này.
- **Clean Architecture, ai giữ dữ liệu gì** (`docs/design/layers.md` §1.1): chỉ **Pokémon** (nhiều feature cùng dùng) nằm ở `:business:*` — `:business:pokemon:api` = model + use case interface (Kotlin thuần); `:business:pokemon:impl` = repository, use case `Impl`, API, DTO, Room (mọi thứ `internal`). Dữ liệu khác, gồm favourite, do **feature sở hữu** giữ trọn trong `:impl`; feature khác chỉ dùng qua `:api` của nó. Data không chứa quyết định nghiệp vụ. Quy định riêng của backend dùng cho mọi request (header, format mã lỗi) nằm ở `:app` (`network/`, bind trong `di/`); feature chỉ biết interface của `:core:network`.
- **Layer (bắt buộc — `docs/design/layers.md`, tự rà theo checklist §5 trước khi commit):** ViewModel chỉ inject UseCase + `Navigator` và chỉ xử lý `AppResult`; UseCase luôn trả `AppResult` / `Flow<AppResult>`; Repository luôn trả `DataResult` / `Flow<DataResult>` và là chỗ duy nhất bắt exception (qua `dataResultOf` / `asDataResult`). Không `try`/`catch` ở ViewModel / UseCase; không `runCatching`. ViewModel **không** biết `Context` / `Resources` / `Application` (không `AndroidViewModel`, không `@ApplicationContext`); text trong UiState là `UiText` / `UiMessage` (`:ui:state`), chỉ resolve ở Compose (`asString()`) — string resource hay text từ server, View xử lý như nhau. ViewModel không import gì của `ui.designsystem`. Module `:konsist` kiểm tra tự động (`docs/design/layers.md` §5).
- `:feature:*:api` chỉ chứa `NavKey`, use case interface (chỉ khi module khác cần), model cho use case, extension point. Repository / DAO / DTO luôn `internal` trong `:impl`: interface repository ở `impl/domain/repository/`, cài đặt ở `impl/data/repository/`; `domain` không import `data` (layers.md §5 luật 13).
- **Cấu trúc package** (layers.md §1.3, `:konsist` kiểm tra — luật 14): trong `:feature:*:impl`: `presentation/[components/]` khi chỉ có **một màn**, từ hai màn mới chia `presentation/<screen>/[components/]`; `domain/{model,usecase,repository}/`, `data/{remote,local,repository}/`, cùng `di/`, `navigation/` và package platform. `:business:<model>:impl` theo cùng cấu trúc (`domain/`, `data/`, `di/`); `:api` phẳng như feature api. Một file một kiểu chính; chỉ tạo thư mục khi có file; thư mục = package.
- **Mỗi use case một file**, tên file theo use case: interface + `Impl` cùng module thì ở chung `XxxUseCase.kt` (interface trước); interface ở `:feature:*:api` mà `Impl` ở `:impl` thì `XxxUseCase.kt` (api) + `XxxUseCaseImpl.kt` (impl). Kiểu / hằng số là kết quả hoặc tham số của riêng một use case nằm cùng file đó. Test: `XxxUseCaseTest.kt`, fake / fixture dùng chung nằm ở file hỗ trợ của package. `:konsist` kiểm tra luật này ở `src/main` (layers.md §5 luật 12).
- Key điều hướng đặt tên `XxxNavKey` (implement `NavKey` của Navigation 3), vd. `HomeNavKey`, `DetailsNavKey(pokemonId)` — tránh nhầm với key của storage / Room / Compose `key()`.
- Mỗi screen: `XxxUiState`, `XxxUiAction`, `XxxViewModel` (`uiState: StateFlow`, `onAction()`), `XxxRoute.kt` (chỉ root, biết ViewModel), `XxxScreen.kt` (stateless, preview được), `XxxPreviews.kt`.
- Không hardcode string: mọi text và `contentDescription` nằm trong module `:ui:translation` (từ T07a; trước T15d là `:translation`), trong `values/strings.xml` (en) và `values-vi/strings.xml` (vi); key có tiền tố module (`home_`, `details_`...). Chuỗi không cần dịch (vd. `app_name`) đặt ở `values/non-translation.xml`. Chỉ có hai file này. Module khác import `com.khangtm.pokepoke.ui.translation.R`. `:debugtool` giữ strings riêng, chỉ cần `values/`. Ngoại lệ duy nhất về string: `app/src/<flavor>/res/values/non-translation.xml` được override key **đã có** trong `:ui:translation` (hiện chỉ `app_name`) theo flavor, không thêm key mới. Ngoài string, `app/src/<flavor>/res` chỉ chứa icon launcher (`drawable/ic_launcher_foreground.xml`) và override màu `pushnotification_accent` của `:feature:pushnotification:impl` trong `values/colors.xml` (`docs/design/build.md` §4a).
- Màu của hai trang đa nền tảng do app đưa vào từ `ColorScheme` đang vẽ: đổi màu / thêm giao diện chỉ sửa `:ui:designsystem`, **không cần phát hành lại thư viện cross**.
- Không dùng `!!`; không `GlobalScope`; coroutine dùng dispatcher inject (`@IoDispatcher`).
- Tên test: backtick mô tả hành vi, vd. ``fun `offline with cache emits content once`()``.

## Lệnh

| Mục đích | Lệnh |
|---|---|
| Build (mọi variant; `prodRelease` cần `configs/signing/release.*`) | `./gradlew assembleDebug assembleRelease` |
| Build một variant | `./gradlew :app:assembleDevDebug` (hoặc `QaDebug`, `QaRelease`, `StgDebug`, `StgRelease`, `ProdDebug`, `ProdRelease`) |
| Unit test `:app` | `./gradlew :app:testDevDebugUnitTest` |
| Check một module | `./gradlew :<module>:check` |
| Ghi / kiểm tra screenshot | `./gradlew recordRoborazziDebug` / `./gradlew verifyRoborazziDebug` |
| Toàn bộ | `./gradlew check verifyRoborazziDebug koverVerify` |
| Phát qa / stg / prod (user; agent chỉ `dry_run:true`) | `bundle exec fastlane distribute_qa` / `distribute_stg` / `distribute_prod` (build.md §12.6) |
