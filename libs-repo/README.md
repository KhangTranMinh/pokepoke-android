# libs-repo

Repo Maven dạng file cho thư viện không có trên registry (`settings.gradle.kts` chỉ tìm group `com.khangtm.pokepoke` và các group con ở đây). Commit cùng app nên CI / CD build được, không cần `mavenLocal` hay token.

## `com.khangtm.pokepoke:rewards:0.5.0`

Trang Compose Multiplatform của repo `pokepoke-crossplatform`, build từ commit `cdd2624` (C12: nhãn công nghệ cho người test, `docs/host-api.md` của repo đó). Version khai báo ở `gradle/libs.versions.toml` (`rewards`).

Chỉ commit phần app Android cần: `.module` + `.pom` của `rewards` và `.aar` + `.module` + `.pom` của `rewards-android`. Không commit klib iOS, sources jar, jar metadata, checksum.

Cập nhật (đổi version ở repo cross-platform trước; publish đè cùng version thì Gradle có thể dùng bản cache):

```sh
# trong repo pokepoke-crossplatform
cd cmp
export JAVA_HOME=$(/usr/libexec/java_home -v 21) ANDROID_HOME=$HOME/Library/Android/sdk
./gradlew :rewards:publishAllPublicationsToDirRepository

# trong repo app
SRC=<đường dẫn repo cross>/cmp/build/maven/com/khangtm/pokepoke
DST=libs-repo/com/khangtm/pokepoke
V=0.5.0
mkdir -p $DST/rewards/$V $DST/rewards-android/$V
cp $SRC/rewards/$V/rewards-$V.{module,pom} $DST/rewards/$V/
cp $SRC/rewards-android/$V/rewards-android-$V.{aar,module,pom} $DST/rewards-android/$V/
```

Rồi sửa commit nguồn ở trên và xóa thư mục version cũ.

## `com.khangtm.pokepoke.collection:flutter_release:0.3.0`

Trang bộ sưu tập Flutter của cùng repo, build từ commit `cdd2624` (C12) bằng Flutter 3.50.4, JDK 21. Version khai báo ở `gradle/libs.versions.toml` (`collection`). Kéo theo `collection_host_release` (lớp bọc Kotlin, cũng ở đây) và engine `io.flutter:*` (tải từ `https://storage.googleapis.com/download.flutter.io`, khai trong `settings.gradle.kts`).

Chỉ commit `.aar` + `.module` + `.pom` của hai artifact. AAR chỉ có bản release (dùng cả cho build debug của app), ABI `arm64-v8a`, `armeabi-v7a`, `x86_64`.

```sh
# trong repo pokepoke-crossplatform
cd flutter/collection
export JAVA_HOME=$(/usr/libexec/java_home -v 21) ANDROID_HOME=$HOME/Library/Android/sdk
flutter build aar --no-debug --no-profile --build-number 0.3.0

# trong repo app
SRC=<đường dẫn repo cross>/flutter/collection/build/host/outputs/repo/com/khangtm/pokepoke
DST=libs-repo/com/khangtm/pokepoke
V=0.3.0
for a in collection/flutter_release collection_host/collection_host_release; do
  n=${a#*/}; mkdir -p $DST/$a/$V; cp $SRC/$a/$V/$n-$V.{aar,module,pom} $DST/$a/$V/
done
```

Rồi sửa commit nguồn ở trên, xóa thư mục version cũ. Đổi Flutter thì engine đổi theo (hash trong `.pom`).
